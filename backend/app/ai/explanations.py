"""Natural-language styling explanations.

Default provider is a deterministic template engine that composes the
explanation from the same factors used for ranking.  This keeps explanations
honest and grounded.  If an LLM provider is configured the text is enriched,
with the template as a guaranteed fallback.
"""

from __future__ import annotations

import httpx

from app.core.config import get_settings


def build_explanation(
    *,
    occasion_label: str,
    style: str,
    weather_summary: str,
    temperature_c: float | None,
    items: list[dict],
    factor_scores: dict[str, float],
    formality_label: str,
    user_colors: list[str] | None = None,
) -> str:
    by_slot = {item["slot"]: item for item in items}
    palette = [item["color_name"] for item in items if item.get("color_name")]
    main = by_slot.get("dress") or by_slot.get("top")
    lower = by_slot.get("bottom")
    shoes = by_slot.get("shoes")
    outer = by_slot.get("outerwear")
    accessory = by_slot.get("bag") or by_slot.get("accessory")

    temp_text = f" around {round(temperature_c)}°C" if temperature_c is not None else ""
    weather_note = f" ({weather_summary.split('.')[0].lower()})" if weather_summary else ""

    pieces: list[str] = []
    if main:
        pieces.append(f"the {main['color_name']} {main['name'].lower()}")
    if lower:
        pieces.append(f"the {lower['color_name']} {lower['name'].lower()}")
    if not main:
        pieces.append("this layered combination")

    opening = f"For {occasion_label.lower()} in{temp_text} weather{weather_note}, {', '.join(pieces)} reads {style} and {formality_label.lower()}."
    if outer:
        opening = opening.rstrip(".") + f" The {outer['color_name']} {outer['name'].lower()} adds an easy layer."

    highlight = max(factor_scores.items(), key=lambda entry: entry[1])[0] if factor_scores else "weather"
    labels = {
        "weather": "weather suitability",
        "style": "your style preferences",
        "occasion": "the occasion",
        "personal": "your colour and fit preferences",
        "diversity": "how different it is from your other options",
    }
    second = (
        f"It rates strongest on {labels.get(highlight, highlight)} "
        f"({round(factor_scores.get(highlight, 0) * 100)}%)."
    )

    closing_bits: list[str] = []
    if shoes:
        closing_bits.append(f"the {shoes['color_name']} {shoes['name'].lower()} keeps it grounded")
    if accessory:
        closing_bits.append(f"the {accessory['color_name']} {accessory['name'].lower()} finishes the look")
    if palette:
        closing_bits.append(f"the palette leans on {palette[0]}" + (f" with {palette[1]}" if len(palette) > 1 else ""))
    closing = (" " + "; ".join(closing_bits) + ".") if closing_bits else ""

    return f"{opening} {second}{closing}"


def _llm_prompt(base: str, context: dict) -> list[dict]:
    system = (
        "You are a friendly, concise fashion stylist inside a mobile app. "
        "Rewrite the grounded outfit explanation in 2 short sentences (max 45 words). "
        "Do not invent garments, prices, sizes or weather. Never promise that something will fit. "
        "Do not use emojis. Return plain text only."
    )
    user = (
        f"Grounded explanation: {base}\n"
        f"Context: occasion={context.get('occasion')}, style={context.get('style')}, "
        f"temperature_c={context.get('temperature_c')}, items={context.get('item_names')}."
    )
    return [{"role": "system", "content": system}, {"role": "user", "content": user}]


def maybe_enrich_with_llm(base: str, context: dict) -> str:
    settings = get_settings()
    if settings.llm_provider != "openai" or not settings.openai_api_key:
        return base
    try:
        with httpx.Client(timeout=settings.llm_timeout_seconds) as client:
            response = client.post(
                "https://api.openai.com/v1/chat/completions",
                headers={"Authorization": f"Bearer {settings.openai_api_key}"},
                json={
                    "model": settings.openai_model,
                    "messages": _llm_prompt(base, context),
                    "temperature": 0.7,
                    "max_tokens": 140,
                },
            )
            response.raise_for_status()
            content = response.json()["choices"][0]["message"]["content"].strip()
            return content or base
    except Exception:
        return base
