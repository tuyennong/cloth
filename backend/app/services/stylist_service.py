"""AI Stylist recommendation engine.

A transparent, rule-based ranker with the starting weights from the product
specification:

    weather suitability 0.30
    style preference    0.25
    occasion            0.20
    personal fit        0.15
    diversity           0.10

Candidate outfits are composed from the user's wardrobe (optionally enriched
with catalog items), scored, then selected greedily with a novelty penalty so
five to ten suggestions do not collapse into near-duplicates.  Explanations are
grounded in the same factors; an optional LLM only rewrites the wording.
"""

from __future__ import annotations

import math
import random
import time
from dataclasses import dataclass, field
from datetime import datetime

from sqlalchemy import select
from sqlalchemy.orm import Session, selectinload

from app.ai.explanations import build_explanation, maybe_enrich_with_llm
from app.core.common import clamp, jaccard, season_for, utcnow
from app.core.config import get_settings
from app.core.errors import NotFoundError, ValidationAppError
from app.core.vocabulary import DISCLAIMER, OCCASION_MAP, STYLES
from app.models import CatalogItem, ClothingItem, Outfit, Recommendation, User
from app.repositories import catalog_repository, outfit_repository, wardrobe_repository
from app.schemas.stylist import GenerateRequest, ReplaceItemRequest
from app.services import outfit_preview, serializers, weather_service

WEIGHTS = {"weather": 0.30, "style": 0.25, "occasion": 0.20, "personal": 0.15, "diversity": 0.10}

SLOT_BY_CATEGORY = {
    "tops": "top",
    "bottoms": "bottom",
    "dresses": "dress",
    "outerwear": "outerwear",
    "shoes": "shoes",
    "bags": "bag",
    "accessories": "accessory",
}

CORE_SLOTS = {"top", "bottom", "dress"}
REQUIRED_CATEGORIES = {"tops", "bottoms", "dresses"}

STYLE_RELATIONS = {
    "minimal": {"classic", "casual", "elegant"},
    "classic": {"minimal", "preppy", "elegant"},
    "casual": {"minimal", "street", "sporty"},
    "street": {"casual", "sporty", "edgy"},
    "romantic": {"elegant", "bohemian"},
    "sporty": {"casual", "street"},
    "elegant": {"classic", "minimal", "romantic"},
    "bohemian": {"romantic", "casual"},
    "preppy": {"classic", "casual"},
    "edgy": {"street", "minimal"},
}

NEUTRAL_COLORS = {"cream", "white", "black", "beige", "charcoal", "grey", "gray", "neutral", "denim blue"}

COLOR_HARMONY = {
    frozenset(pair)
    for pair in [
        ("soft pink", "lavender"),
        ("soft pink", "mint"),
        ("soft pink", "peach"),
        ("lavender", "mint"),
        ("lavender", "peach"),
        ("mint", "peach"),
        ("soft pink", "denim blue"),
        ("lavender", "denim blue"),
        ("mint", "terracotta"),
        ("peach", "sage"),
        ("sage", "terracotta"),
        ("denim blue", "mint"),
    ]
}

KID_AGE_GROUPS = {"baby", "primary_school", "middle_school"}


@dataclass
class Candidate:
    key: str
    item_id: str
    slot: str
    name: str
    category_slug: str
    category_name: str
    color_name: str
    color_hex: str
    pattern: str
    formality: int
    style_tags: list[str]
    seasons: list[str]
    image_path: str | None
    source_type: str
    is_owned: bool
    brand: str | None
    price: float | None
    currency: str
    clothing_item_id: str | None = None
    catalog_item_id: str | None = None
    snapshot: dict = field(default_factory=dict)

    @property
    def color_key(self) -> str:
        return (self.color_name or "neutral").strip().lower()


@dataclass
class ScoredOutfit:
    candidates: list[Candidate]
    weather: float
    style: float
    occasion: float
    personal: float
    palette: float
    base: float
    factors: dict[str, float] = field(default_factory=dict)
    details: dict[str, str] = field(default_factory=dict)

    @property
    def ids(self) -> set[str]:
        return {candidate.item_id for candidate in self.candidates}

    @property
    def by_slot(self) -> dict[str, Candidate]:
        return {candidate.slot: candidate for candidate in self.candidates}


# ---------------------------------------------------------------------------
# Candidate pool
# ---------------------------------------------------------------------------
def _candidate_from_clothing(item: ClothingItem, settings) -> Candidate:
    slot = SLOT_BY_CATEGORY.get(item.category_slug)
    if not slot:
        return None  # type: ignore[return-value]
    snapshot = serializers.snapshot_from_clothing(item, settings)
    return Candidate(
        key=f"owned:{item.id}",
        item_id=item.id,
        slot=slot,
        name=item.name,
        category_slug=item.category_slug,
        category_name=snapshot["category_name"],
        color_name=item.color_name,
        color_hex=item.color_hex,
        pattern=item.pattern,
        formality=item.formality,
        style_tags=[tag.lower() for tag in (item.style_tags or [])],
        seasons=[season.lower() for season in (item.seasons or [])],
        image_path=item.image_path,
        source_type=item.source_type,
        is_owned=item.source_type == "real",
        brand=item.brand,
        price=item.price,
        currency=item.currency,
        clothing_item_id=item.id,
        catalog_item_id=item.catalog_item_id,
        snapshot=snapshot,
    )


def _candidate_from_catalog(item: CatalogItem, settings) -> Candidate:
    slot = SLOT_BY_CATEGORY.get(item.category_slug)
    if not slot:
        return None  # type: ignore[return-value]
    snapshot = serializers.snapshot_from_catalog(item, settings)
    return Candidate(
        key=f"catalog:{item.id}",
        item_id=item.id,
        slot=slot,
        name=item.title,
        category_slug=item.category_slug,
        category_name=snapshot["category_name"],
        color_name=item.color_name,
        color_hex=item.color_hex,
        pattern=item.pattern,
        formality=item.formality,
        style_tags=[tag.lower() for tag in (item.style_tags or [])],
        seasons=[season.lower() for season in (item.seasons or [])],
        image_path=item.image_path,
        source_type="catalog",
        is_owned=False,
        brand=item.brand,
        price=item.price,
        currency=item.currency,
        catalog_item_id=item.id,
        snapshot=snapshot,
    )


def build_pool(
    db: Session,
    user: User,
    include_catalog: bool,
    owned_catalog_ids: set[str],
) -> tuple[dict[str, list[Candidate]], int, int]:
    settings = get_settings()
    pool: dict[str, list[Candidate]] = {slot: [] for slot in SLOT_BY_CATEGORY.values()}
    owned_items = wardrobe_repository.all_items_for_styling(db, user.id)
    for item in owned_items:
        candidate = _candidate_from_clothing(item, settings)
        if candidate:
            pool[candidate.slot].append(candidate)

    catalog_count = 0
    if include_catalog:
        for catalog_item in catalog_repository.list_all(db):
            if catalog_item.id in owned_catalog_ids:
                continue
            candidate = _candidate_from_catalog(catalog_item, settings)
            if candidate:
                pool[candidate.slot].append(candidate)
                catalog_count += 1

    return pool, len(owned_items), catalog_count


# ---------------------------------------------------------------------------
# Scoring
# ---------------------------------------------------------------------------
def _weather_fit(candidate: Candidate, weather: dict, season: str) -> float:
    temperature = weather.get("temperature_c")
    temperature = 20.0 if temperature is None else float(temperature)
    condition = weather.get("condition_code") or "clear"
    precipitation = weather.get("precipitation_chance") or 0
    seasons = set(candidate.seasons)
    name = candidate.name.lower()

    score = 1.0
    if seasons and season not in seasons:
        score -= 0.22
        if temperature >= 30 and "summer" not in seasons:
            score -= 0.10
        if temperature <= 8 and "winter" not in seasons:
            score -= 0.12

    if temperature >= 30:
        if candidate.slot == "outerwear":
            score -= 0.55
        if "summer" in seasons:
            score += 0.06
        if candidate.category_slug == "dresses":
            score += 0.04
    elif 26 <= temperature < 30:
        if candidate.slot == "outerwear":
            score -= 0.30
        if "summer" in seasons:
            score += 0.05
    elif 17 <= temperature < 26:
        if candidate.slot == "outerwear":
            score -= 0.05
    elif 9 <= temperature < 17:
        if candidate.slot == "outerwear":
            score += 0.10
        if "autumn" in seasons or "winter" in seasons:
            score += 0.04
    else:
        if candidate.slot == "outerwear":
            score += 0.14
        if "winter" in seasons:
            score += 0.06
        if any(word in name for word in ("boot", "wool", "knit", "fleece", "coat", "puffer")):
            score += 0.06
        if candidate.slot == "dresses":
            score -= 0.12

    if condition in {"rain", "showers", "thunderstorm"} or precipitation >= 60:
        if candidate.slot == "outerwear":
            score += 0.12
        elif candidate.slot == "shoes":
            score -= 0.14
        elif candidate.slot == "bag":
            score -= 0.10
        elif candidate.slot in {"top", "bottom"}:
            score -= 0.05
        if any(word in name for word in ("rain", "water", "leather", "boot")):
            score += 0.06

    if (weather.get("wind_kph") or 0) >= 28:
        if candidate.slot == "dresses":
            score -= 0.08
        if candidate.slot == "outerwear":
            score += 0.05

    return clamp(score)


def _style_fit(candidate: Candidate, requested_style: str, occasion_styles: set[str]) -> float:
    tags = set(candidate.style_tags)
    if requested_style in tags:
        score = 1.0
    elif tags & STYLE_RELATIONS.get(requested_style, set()):
        score = 0.80
    elif not tags:
        score = 0.58
    else:
        score = 0.48
    if tags & occasion_styles:
        score = min(1.0, score + 0.08)
    return score


def _occasion_fit(candidate: Candidate, low: int, high: int, occasion: str) -> float:
    if low <= candidate.formality <= high:
        score = 1.0
    else:
        distance = low - candidate.formality if candidate.formality < low else candidate.formality - high
        score = clamp(1.0 - 0.18 * distance, 0.05, 1.0)
    if occasion == "sport" and "sporty" in candidate.style_tags:
        score = min(1.0, score + 0.12)
    if occasion == "formal" and candidate.formality >= 4:
        score = min(1.0, score + 0.05)
    return score


def _personal_fit(
    candidate: Candidate,
    preferences,
    measurements,
    age_group: str,
    target_formality: int,
) -> float:
    score = 0.55
    favorites = {str(color).strip().lower() for color in (preferences.favorite_colors or [])}
    avoids = {str(color).strip().lower() for color in (preferences.avoid_colors or [])}
    if candidate.color_key in favorites:
        score += 0.30
    if candidate.color_key in avoids:
        score -= 0.45

    distance = abs(candidate.formality - target_formality)
    score += max(0.0, 0.12 - distance * 0.03)

    preferred_fit = (measurements.preferred_fit or "regular").lower() if measurements else "regular"
    if preferred_fit in set(candidate.style_tags):
        score += 0.10
    if preferred_fit in {"relaxed", "oversized"} and "casual" in candidate.style_tags:
        score += 0.03

    comfort = preferences.comfort_priority or 3
    if candidate.slot == "shoes":
        score += (5 - candidate.formality) * 0.02 * (comfort / 3)
    if age_group in KID_AGE_GROUPS and candidate.formality >= 4:
        score -= 0.18
    if age_group == "senior" and comfort >= 4 and candidate.slot in {"shoes", "bottoms"}:
        score += 0.05
    return clamp(score)


def _harmony(color_a: str, color_b: str) -> float:
    a, b = color_a.strip().lower(), color_b.strip().lower()
    if a == b:
        return 1.0
    if a in NEUTRAL_COLORS or b in NEUTRAL_COLORS:
        return 0.93
    if frozenset((a, b)) in COLOR_HARMONY:
        return 1.0
    return 0.55


def _palette_score(candidates: list[Candidate]) -> float:
    colors = [candidate.color_key for candidate in candidates if candidate.slot in {"top", "bottom", "dress", "outerwear", "shoes"}]
    if len(colors) < 2:
        return 0.85
    pairs = [math.comb(len(colors), 2)]
    total = 0.0
    for i in range(len(colors)):
        for j in range(i + 1, len(colors)):
            total += _harmony(colors[i], colors[j])
    return total / max(1, pairs[0])


def _score_outfit(
    candidates: list[Candidate],
    *,
    weather: dict,
    season: str,
    requested_style: str,
    occasion: str,
    occasion_styles: set[str],
    low_formality: int,
    high_formality: int,
    target_formality: int,
    preferences,
    measurements,
    age_group: str,
) -> ScoredOutfit:
    layering = {candidate.slot: candidate for candidate in candidates}
    temperature = float(weather.get("temperature_c") or 20)
    condition = weather.get("condition_code") or "clear"
    precipitation = weather.get("precipitation_chance") or 0

    weather_scores = [_weather_fit(candidate, weather, season) for candidate in candidates]
    weather_score = sum(weather_scores) / len(weather_scores)
    has_outer = "outerwear" in layering
    if temperature < 16 and not has_outer:
        weather_score -= 0.20
    if temperature < 6 and not has_outer:
        weather_score -= 0.15
    if (condition in {"rain", "showers", "thunderstorm"} or precipitation >= 65) and not has_outer:
        weather_score -= 0.10
    if temperature > 28 and has_outer:
        weather_score -= 0.12
    weather_score = clamp(weather_score)

    style_scores = [_style_fit(candidate, requested_style, occasion_styles) for candidate in candidates]
    palette = _palette_score(candidates)
    style_score = clamp(0.80 * (sum(style_scores) / len(style_scores)) + 0.20 * palette)

    occasion_scores = [
        _occasion_fit(candidate, low_formality, high_formality, occasion) for candidate in candidates
    ]
    occasion_score = sum(occasion_scores) / len(occasion_scores)
    if occasion in {"date", "party", "formal"} and "dress" in layering:
        occasion_score = min(1.0, occasion_score + 0.04)
    if occasion == "work" and "dress" in layering and target_formality >= 3:
        occasion_score = min(1.0, occasion_score + 0.03)
    occasion_score = clamp(occasion_score)

    personal_scores = [
        _personal_fit(candidate, preferences, measurements, age_group, target_formality)
        for candidate in candidates
    ]
    favorites = {str(color).strip().lower() for color in (preferences.favorite_colors or [])}
    favorite_present = 1.0 if any(candidate.color_key in favorites for candidate in candidates) else 0.0
    personal_score = clamp(0.72 * (sum(personal_scores) / len(personal_scores)) + 0.18 * palette + 0.10 * favorite_present)

    base = (
        WEIGHTS["weather"] * weather_score
        + WEIGHTS["style"] * style_score
        + WEIGHTS["occasion"] * occasion_score
        + WEIGHTS["personal"] * personal_score
    )

    def describe_layer() -> str:
        if temperature < 16:
            return "Layering keeps it comfortable for the cooler hours."
        if temperature > 28:
            return "Breathable pieces suit the warm weather."
        if condition in {"rain", "showers", "thunderstorm"} or precipitation >= 65:
            return "A light layer covers the chance of rain."
        return "The weight of the pieces matches today's temperatures."

    details = {
        "weather": describe_layer(),
        "style": f"Matches a {requested_style} direction and keeps the palette harmonious.",
        "occasion": f"Formality sits inside the {OCCASION_MAP.get(occasion, {}).get('label', occasion)} range.",
        "personal": "Built around your saved colours, preferred fit and comfort settings.",
        "diversity": "Different enough from the other suggestions to feel like a real alternative.",
    }

    return ScoredOutfit(
        candidates=candidates,
        weather=weather_score,
        style=style_score,
        occasion=occasion_score,
        personal=personal_score,
        palette=palette,
        base=clamp(base),
        factors={},
        details=details,
    )


# ---------------------------------------------------------------------------
# Composition
# ---------------------------------------------------------------------------
def _compose_candidates(
    pool: dict[str, list[Candidate]],
    rng: random.Random,
    *,
    temperature: float,
    condition: str,
    precipitation: int,
    occasion: str,
) -> list[list[Candidate]]:
    dresses = pool.get("dress", [])
    tops = pool.get("top", [])
    bottoms = pool.get("bottom", [])
    shoes = pool.get("shoes", [])
    outerwear = pool.get("outerwear", [])
    bags = pool.get("bag", [])
    accessories = pool.get("accessory", [])

    need_outer = temperature < 17 or condition in {"rain", "showers", "thunderstorm"} or precipitation >= 65
    dress_probability = {
        "formal": 0.75,
        "party": 0.60,
        "date": 0.55,
        "work": 0.25,
        "travel": 0.30,
        "everyday": 0.28,
        "school": 0.12,
        "sport": 0.0,
    }.get(occasion, 0.30)

    combos: list[list[Candidate]] = []
    max_attempts = 90
    for _ in range(max_attempts):
        chosen: list[Candidate] = []
        use_dress = bool(dresses) and (not tops or not bottoms or rng.random() < dress_probability)
        if use_dress:
            chosen.append(rng.choice(dresses))
        else:
            if not tops or not bottoms:
                if dresses:
                    chosen.append(rng.choice(dresses))
                else:
                    continue
            else:
                chosen.append(rng.choice(tops))
                chosen.append(rng.choice(bottoms))

        if shoes:
            chosen.append(rng.choice(shoes))

        if outerwear:
            if need_outer:
                if rng.random() < 0.9:
                    chosen.append(rng.choice(outerwear))
            elif temperature <= 26 and rng.random() < 0.22:
                chosen.append(rng.choice(outerwear))

        if bags and rng.random() < 0.45:
            chosen.append(rng.choice(bags))
        if accessories and rng.random() < 0.22:
            chosen.append(rng.choice(accessories))

        # No duplicate garments within one outfit.
        keys = {candidate.key for candidate in chosen}
        if len(keys) != len(chosen):
            continue
        combos.append(chosen)

    return combos


def _novelty(ids: set[str], selected: list[ScoredOutfit], recent_ids: set[str]) -> float:
    best_similarity = 0.0
    for outfit in selected:
        best_similarity = max(best_similarity, jaccard(ids, outfit.ids))
    recent_similarity = jaccard(ids, recent_ids) if recent_ids else 0.0
    novelty_selected = 1.0 - best_similarity
    novelty_recent = 1.0 - recent_similarity
    return clamp(0.7 * novelty_selected + 0.3 * novelty_recent)


def _name_for(occasion_label: str, style: str, candidates: list[Candidate]) -> str:
    by_slot = {candidate.slot: candidate for candidate in candidates}
    anchor = by_slot.get("dress") or by_slot.get("outerwear") or by_slot.get("top") or candidates[0]
    color = (anchor.color_name or "soft").title()
    return f"{color} {style.title()} Edit" if occasion_label.lower() not in {"everyday", "work"} else f"{occasion_label} · {color} {style.title()}"


def _recent_item_ids(db: Session, user_id: str, limit: int = 3) -> set[str]:
    outfits = list(
        db.scalars(
            select(Outfit)
            .where(Outfit.user_id == user_id)
            .options(selectinload(Outfit.items))
            .order_by(Outfit.created_at.desc())
            .limit(limit)
        )
    )
    ids: set[str] = set()
    for outfit in outfits:
        for outfit_item in outfit.items:
            ids.add(str(outfit_item.snapshot.get("id", "")))
    ids.discard("")
    return ids


def _resolve_style(request: GenerateRequest, preferences, occasion: dict, age_group: str) -> tuple[str, str | None]:
    requested = (request.style or "").strip().lower()
    if requested and requested not in STYLES:
        raise ValidationAppError(
            f"Unknown style '{request.style}'",
            {"allowed": STYLES},
        )
    if not requested:
        if preferences.styles:
            requested = str(preferences.styles[0]).lower()
        else:
            requested = (occasion.get("styles") or ["casual"])[0]
    if requested not in STYLES:
        requested = "casual"

    notice = None
    if age_group in KID_AGE_GROUPS and requested in {"edgy"}:
        requested = "casual"
        notice = "For this age group we leaned into comfortable, age-appropriate styling."
    return requested, notice


def _weather_context(payload: dict) -> dict:
    keys = [
        "location_name",
        "temperature_c",
        "feels_like_c",
        "condition",
        "precipitation_chance",
        "is_day",
        "season",
        "summary",
        "source",
        "planned_time",
    ]
    return {key: payload.get(key) for key in keys}


def _reason_list(scored: ScoredOutfit, novelty: float) -> list[dict]:
    factors = {
        "weather": (scored.weather, "Weather suitability"),
        "style": (scored.style, "Style preference"),
        "occasion": (scored.occasion, "Occasion suitability"),
        "personal": (scored.personal, "Personal fit & colours"),
        "diversity": (novelty, "Outfit diversity"),
    }
    return [
        {
            "factor": key,
            "label": label,
            "score": round(score, 3),
            "weight": WEIGHTS[key],
            "detail": scored.details.get(key, ""),
        }
        for key, (score, label) in factors.items()
    ]


# ---------------------------------------------------------------------------
# Public entry point
# ---------------------------------------------------------------------------
def generate(db: Session, user: User, request: GenerateRequest):
    settings = get_settings()
    occasion_key = (request.occasion or "everyday").strip().lower()
    occasion = OCCASION_MAP.get(occasion_key)
    if not occasion:
        raise ValidationAppError(
            f"Unknown occasion '{request.occasion}'",
            {"allowed": list(OCCASION_MAP.keys())},
        )

    profile = user.profile
    preferences = user.preferences
    measurements = user.measurements
    if not profile or not preferences:
        raise ValidationAppError("Profile is not ready. Complete onboarding first.")

    style, style_notice = _resolve_style(request, preferences, occasion, profile.age_group)
    include_catalog = request.include_catalog if request.include_catalog is not None else preferences.include_catalog
    target_formality = request.formality or preferences.preferred_formality or int(
        round(sum(occasion["formality"]) / 2)
    )
    low_formality, high_formality = occasion["formality"]

    planned_time = request.planned_time
    if planned_time and planned_time.tzinfo:
        planned_time = planned_time.replace(tzinfo=None)

    latitude = request.latitude if request.latitude is not None else profile.latitude
    longitude = request.longitude if request.longitude is not None else profile.longitude
    location_name = request.location or profile.location_name
    weather = weather_service.get_weather(
        db,
        user_id=user.id,
        location_name=location_name,
        latitude=latitude,
        longitude=longitude,
        planned_time=planned_time,
    )
    planned_weather = weather
    if planned_time and weather.get("hourly"):
        # Weather service already picked the planned hour; keep explicit note.
        planned_weather = dict(weather)
        planned_weather["planned_time"] = planned_time.isoformat()
        planned_weather["summary"] = (
            f"Forecast for {planned_time.strftime('%a %H:%M')}: "
            f"{weather.get('summary', '').split('.')[0].lower()}."
        )

    season = planned_weather.get("season") or season_for(utcnow().month)
    owned_catalog_ids = {
        item.catalog_item_id
        for item in wardrobe_repository.all_items_for_styling(db, user.id)
        if item.catalog_item_id
    }
    pool, owned_count, catalog_count = build_pool(db, user, bool(include_catalog), owned_catalog_ids)

    available_slots = [slot for slot, items in pool.items() if items]
    if not (pool["top"] and pool["bottom"]) and not pool["dress"]:
        raise ValidationAppError(
            "Add at least one top and one bottom (or a dress) to your wardrobe first.",
            {
                "hint": "You can add real items from camera/gallery or save catalog pieces.",
                "wardrobe_empty": owned_count == 0,
            },
        )

    weather_snapshot = _weather_context(planned_weather)
    temperature = float(planned_weather.get("temperature_c") or 20)
    condition = planned_weather.get("condition_code") or "clear"
    precipitation = int(planned_weather.get("precipitation_chance") or 0)

    rng = _rng(
        user.id,
        occasion_key,
        style,
        str(int(time.time() // 900)),
        len(_recent_item_ids(db, user.id)),
    )
    combos = _compose_candidates(
        pool,
        rng,
        temperature=temperature,
        condition=condition,
        precipitation=precipitation,
        occasion=occasion_key,
    )

    scored_by_signature: dict[frozenset[str], ScoredOutfit] = {}
    for combo in combos:
        signature = frozenset(candidate.key for candidate in combo)
        if signature in scored_by_signature:
            continue
        scored_by_signature[signature] = _score_outfit(
            combo,
            weather=planned_weather,
            season=season,
            requested_style=style,
            occasion=occasion_key,
            occasion_styles=set(occasion.get("styles", [])),
            low_formality=low_formality,
            high_formality=high_formality,
            target_formality=target_formality,
            preferences=preferences,
            measurements=measurements,
            age_group=profile.age_group,
        )

    if not scored_by_signature:
        raise ValidationAppError(
            "Not enough wardrobe variety to build an outfit. Add another top, bottom or pair of shoes.",
            {"available_slots": available_slots},
        )

    recent_ids = _recent_item_ids(db, user.id, limit=3)
    remaining = list(scored_by_signature.values())
    selected: list[ScoredOutfit] = []
    selected_novelty: list[float] = []
    requested_count = request.count
    while remaining and len(selected) < requested_count:
        best_index = 0
        best_total = -1.0
        best_novelty = 0.0
        for index, candidate_outfit in enumerate(remaining):
            novelty = _novelty(candidate_outfit.ids, selected, recent_ids)
            similarity_cap_ok = all(
                jaccard(candidate_outfit.ids, chosen.ids) <= 0.80 for chosen in selected
            )
            total = candidate_outfit.base + WEIGHTS["diversity"] * novelty
            if not similarity_cap_ok:
                total -= 0.04
            if total > best_total:
                best_total = total
                best_index = index
                best_novelty = novelty
        winner = remaining.pop(best_index)
        if len(selected) >= 3 and best_novelty < 0.12 and len(remaining) > requested_count - len(selected):
            continue
        selected.append(winner)
        selected_novelty.append(best_novelty)

    if not selected and scored_by_signature:
        fallback = max(scored_by_signature.values(), key=lambda outfit: outfit.base)
        selected = [fallback]
        selected_novelty = [1.0]

    # Re-rank by the final weighted score (base + diversity) for display.
    ranked = sorted(
        zip(selected, selected_novelty),
        key=lambda pair: pair[0].base + WEIGHTS["diversity"] * pair[1],
        reverse=True,
    )

    recommendations = []
    now = utcnow()
    for rank, (scored, novelty) in enumerate(ranked, start=1):
        factors = {
            "weather": scored.weather,
            "style": scored.style,
            "occasion": scored.occasion,
            "personal": scored.personal,
            "diversity": novelty,
        }
        final_score = clamp(
            scored.base + WEIGHTS["diversity"] * novelty
        )
        explanation = build_explanation(
            occasion_label=occasion["label"],
            style=style,
            weather_summary=planned_weather.get("summary", ""),
            temperature_c=temperature,
            items=[
                {
                    "slot": candidate.slot,
                    "name": candidate.name,
                    "color_name": candidate.color_name,
                }
                for candidate in scored.candidates
            ],
            factor_scores=factors,
            formality_label=f"formality {target_formality}/5",
            user_colors=list(preferences.favorite_colors or []),
        )
        if rank == 1:
            explanation = maybe_enrich_with_llm(
                explanation,
                {
                    "occasion": occasion_key,
                    "style": style,
                    "temperature_c": temperature,
                    "item_names": [candidate.name for candidate in scored.candidates],
                },
            )

        snapshot_items = [
            {
                "slot": candidate.slot,
                "snapshot": candidate.snapshot,
                "clothing_item_id": candidate.clothing_item_id,
                "catalog_item_id": candidate.catalog_item_id,
            }
            for candidate in scored.candidates
        ]
        outfit = outfit_repository.create_outfit(
            db,
            user_id=user.id,
            name=_name_for(occasion["label"], style, scored.candidates),
            occasion=occasion_key,
            style=style,
            formality_target=target_formality,
            explanation=explanation,
            score=final_score,
            weather=weather_snapshot,
            items=snapshot_items,
        )
        preview_path = outfit_preview.compose_outfit_preview(
            user.id,
            outfit.name,
            f"{occasion['label']} · {planned_weather.get('location_name', '')} · {round(temperature)}°C",
            [{"item": candidate.snapshot} for candidate in scored.candidates],
            settings,
        )
        if preview_path:
            outfit.preview_path = preview_path
            db.add(outfit)
            db.commit()
            db.refresh(outfit)

        recommendation = Recommendation(
            user_id=user.id,
            outfit_id=outfit.id,
            occasion=occasion_key,
            style=style,
            context={
                "weather": weather_snapshot,
                "style": style,
                "formality_target": target_formality,
                "include_catalog": bool(include_catalog),
                "age_group": profile.age_group,
                "factors": factors,
                "planned_time": planned_time.isoformat() if planned_time else None,
            },
            score=final_score,
            rank=rank,
            explanation=explanation,
        )
        db.add(recommendation)
        db.commit()
        db.refresh(recommendation)

        recommendations.append(
            {
                "id": recommendation.id,
                "rank": rank,
                "score": round(final_score, 4),
                "explanation": explanation,
                "reasons": _reason_list(scored, novelty),
                "outfit": serializers.outfit_out(outfit, settings),
            }
        )
        scored.factors = factors

    notice = style_notice
    if len(recommendations) < request.count:
        message = (
            f"Showing {len(recommendations)} of {request.count} looks — add a few more wardrobe items "
            "for richer variety."
        )
        notice = f"{notice} {message}" if notice else message

    context = {
        "occasion": occasion_key,
        "style": style,
        "formality_target": target_formality,
        "include_catalog": bool(include_catalog),
        "planned_time": planned_time,
        "weather": serializers.weather_context_payload(weather_snapshot),
        "wardrobe_items_considered": owned_count,
        "catalog_items_considered": catalog_count,
        "diversity_rule": "Greedy selection with similarity cap (Jaccard ≤ 0.80) and a 10% novelty weight.",
    }
    return {
        "recommendations": recommendations,
        "context": context,
        "generated_at": now,
        "disclaimer": DISCLAIMER,
        "notice": notice,
    }


# ---------------------------------------------------------------------------
# Replace an individual item
# ---------------------------------------------------------------------------
def _outfit_item_snapshot(candidate: Candidate) -> dict:
    return dict(candidate.snapshot)


def replace_item(db: Session, user: User, request: ReplaceItemRequest):
    settings = get_settings()
    recommendation = None
    if request.recommendation_id:
        recommendation = db.scalar(
            select(Recommendation).where(
                Recommendation.id == request.recommendation_id,
                Recommendation.user_id == user.id,
            )
        )
        if not recommendation or not recommendation.outfit_id:
            raise NotFoundError("Recommendation not found")
        outfit = outfit_repository.get_outfit(db, user.id, recommendation.outfit_id)
    else:
        outfit = outfit_repository.get_outfit(db, user.id, request.outfit_id or "")

    if not outfit:
        raise NotFoundError("Outfit not found")

    slot = request.slot.lower()
    current_items = list(outfit.items)
    slots_present = {item.slot for item in current_items}
    if slot not in slots_present:
        raise ValidationAppError(
            f"This outfit has no '{slot}' item to replace.",
            {"slots": sorted(slots_present)},
        )

    context = recommendation.context if recommendation else {}
    stored_weather = outfit.weather or {}
    style = outfit.style
    occasion_key = outfit.occasion
    occasion = OCCASION_MAP.get(occasion_key, OCCASION_MAP["everyday"])
    profile = user.profile
    preferences = user.preferences
    measurements = user.measurements
    target_formality = outfit.formality_target
    low_formality, high_formality = occasion["formality"]
    season = stored_weather.get("season") or season_for(utcnow().month)
    include_catalog = request.include_catalog if request.include_catalog is not None else bool(
        context.get("include_catalog", preferences.include_catalog)
    )

    current_snapshot = next(item.snapshot for item in current_items if item.slot == slot)
    current_id = str(current_snapshot.get("id", ""))
    existing_slots = {item.slot: item for item in current_items}

    owned_catalog_ids = {
        item.catalog_item_id
        for item in wardrobe_repository.all_items_for_styling(db, user.id)
        if item.catalog_item_id
    }
    pool, _, _ = build_pool(db, user, include_catalog, owned_catalog_ids)
    candidates = [
        candidate for candidate in pool.get(slot, []) if candidate.item_id != current_id
    ]
    if not candidates:
        raise ValidationAppError(
            f"No alternative '{slot}' items available. Add more pieces to your wardrobe or catalog.",
            {"slot": slot},
        )

    options: list[tuple[Candidate, float, ScoredOutfit, float]] = []
    for candidate in candidates:
        trial: list[Candidate] = []
        for outfit_item in current_items:
            if outfit_item.slot == slot:
                trial.append(candidate)
            else:
                trial.append(_candidate_from_snapshot(outfit_item.snapshot))
        novelty = 0.5
        scored = _score_outfit(
            trial,
            weather=stored_weather,
            season=season,
            requested_style=style,
            occasion=occasion_key,
            occasion_styles=set(occasion.get("styles", [])),
            low_formality=low_formality,
            high_formality=high_formality,
            target_formality=target_formality,
            preferences=preferences,
            measurements=measurements,
            age_group=profile.age_group,
        )
        total = scored.base + WEIGHTS["diversity"] * novelty
        options.append((candidate, total, scored, novelty))

    options.sort(key=lambda entry: entry[1], reverse=True)
    current_scored = _score_outfit(
        [_candidate_from_snapshot(item.snapshot) for item in current_items],
        weather=stored_weather,
        season=season,
        requested_style=style,
        occasion=occasion_key,
        occasion_styles=set(occasion.get("styles", [])),
        low_formality=low_formality,
        high_formality=high_formality,
        target_formality=target_formality,
        preferences=preferences,
        measurements=measurements,
        age_group=profile.age_group,
    )

    top_options = []
    for candidate, total, scored, _ in options[: request.limit]:
        deltas = {
            "weather": scored.weather - current_scored.weather,
            "style": scored.style - current_scored.style,
            "occasion": scored.occasion - current_scored.occasion,
            "personal": scored.personal - current_scored.personal,
        }
        factor, delta = max(deltas.items(), key=lambda entry: entry[1])
        if delta < -0.02:
            reason = "A close alternative that keeps the outfit balanced."
        else:
            reason = {
                "weather": "Better suited to the forecast and temperature.",
                "style": f"Closer to your {style} style preference.",
                "occasion": "A stronger formality match for this occasion.",
                "personal": "Closer to your favourite colours and fit preferences.",
            }[factor]
        snapshot = dict(candidate.snapshot)
        snapshot["image_url"] = serializers.media_url(candidate.image_path, settings)
        snapshot.pop("image_path", None)
        top_options.append({"item": snapshot, "score": round(total, 4), "reason": reason})

    updated_outfit = None
    if request.replacement_item_id:
        replacement = next(
            (option for option in candidates if option.item_id == request.replacement_item_id), None
        )
        if replacement is None:
            raise ValidationAppError(
                "The replacement item is not available in your wardrobe or the catalog.",
                {"slot": slot},
            )
        target_item = existing_slots[slot]
        target_item.snapshot = _outfit_item_snapshot(replacement)
        target_item.clothing_item_id = replacement.clothing_item_id
        target_item.catalog_item_id = replacement.catalog_item_id
        db.add(target_item)

        # Regenerate explanation with the updated composition.
        factors = {
            "weather": current_scored.weather,
            "style": current_scored.style,
            "occasion": current_scored.occasion,
            "personal": current_scored.personal,
            "diversity": 0.5,
        }
        outfit.score = clamp(current_scored.base + WEIGHTS["diversity"] * 0.5)
        outfit.explanation = build_explanation(
            occasion_label=occasion["label"],
            style=style,
            weather_summary=stored_weather.get("summary", ""),
            temperature_c=stored_weather.get("temperature_c"),
            items=[
                {
                    "slot": item.slot,
                    "name": item.snapshot.get("name", ""),
                    "color_name": item.snapshot.get("color_name", ""),
                }
                for item in current_items
            ],
            factor_scores=factors,
            formality_label=f"formality {target_formality}/5",
        )
        db.add(outfit)
        db.commit()
        db.refresh(outfit)

        preview_path = outfit_preview.compose_outfit_preview(
            user.id,
            outfit.name,
            f"{occasion['label']} · {stored_weather.get('location_name', '')} · updated look",
            [{"item": item.snapshot} for item in outfit.items],
            settings,
        )
        if preview_path:
            outfit.preview_path = preview_path
            db.add(outfit)
            db.commit()
            db.refresh(outfit)

        if request.recommendation_id:
            recommendation.score = outfit.score
            recommendation.explanation = outfit.explanation
            db.add(recommendation)
            db.commit()
        updated_outfit = serializers.outfit_out(outfit, settings)

    return {
        "slot": slot,
        "options": top_options,
        "updated_outfit": updated_outfit,
        "disclaimer": DISCLAIMER,
    }


def _candidate_from_snapshot(snapshot: dict) -> Candidate:
    return Candidate(
        key=f"snapshot:{snapshot.get('id', '')}",
        item_id=str(snapshot.get("id", "")),
        slot=SLOT_BY_CATEGORY.get(snapshot.get("category_slug", ""), "top"),
        name=snapshot.get("name", "Item"),
        category_slug=snapshot.get("category_slug", ""),
        category_name=snapshot.get("category_name", ""),
        color_name=snapshot.get("color_name", "neutral"),
        color_hex=snapshot.get("color_hex", "#D8D2CE"),
        pattern=snapshot.get("pattern", "solid"),
        formality=int(snapshot.get("formality", 3)),
        style_tags=[str(tag).lower() for tag in snapshot.get("style_tags", [])],
        seasons=[str(season).lower() for season in snapshot.get("seasons", [])],
        image_path=snapshot.get("image_path"),
        source_type=snapshot.get("source_type", "real"),
        is_owned=bool(snapshot.get("is_owned", True)),
        brand=snapshot.get("brand"),
        price=snapshot.get("price"),
        currency=snapshot.get("currency", "USD"),
    )


def _rng(*parts) -> random.Random:
    import hashlib

    seed = hashlib.sha256("|".join(str(part) for part in parts).encode("utf-8")).hexdigest()
    return random.Random(int(seed[:16], 16))
