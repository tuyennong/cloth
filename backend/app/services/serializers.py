"""Serialization helpers shared by multiple endpoints."""

from __future__ import annotations

from app.core.config import Settings
from app.core.security import build_media_url
from app.core.vocabulary import CATEGORY_ICONS, CATEGORY_NAMES
from app.models import CatalogItem, ClothingItem, Outfit


def media_url(path: str | None, settings: Settings) -> str | None:
    return build_media_url(path, settings)


def snapshot_from_clothing(item: ClothingItem, settings: Settings) -> dict:
    return {
        "id": item.id,
        "name": item.name,
        "category_slug": item.category_slug,
        "category_name": CATEGORY_NAMES.get(item.category_slug, item.category_slug.title()),
        "image_path": item.image_path,
        "color_name": item.color_name,
        "color_hex": item.color_hex,
        "formality": item.formality,
        "style_tags": list(item.style_tags or []),
        "source_type": item.source_type,
        "is_owned": item.source_type == "real",
        "brand": item.brand,
        "price": item.price,
        "currency": item.currency,
    }


def snapshot_from_catalog(item: CatalogItem, settings: Settings) -> dict:
    return {
        "id": item.id,
        "name": item.title,
        "category_slug": item.category_slug,
        "category_name": CATEGORY_NAMES.get(item.category_slug, item.category_slug.title()),
        "image_path": item.image_path,
        "color_name": item.color_name,
        "color_hex": item.color_hex,
        "formality": item.formality,
        "style_tags": list(item.style_tags or []),
        "source_type": "catalog",
        "is_owned": False,
        "brand": item.brand,
        "price": item.price,
        "currency": item.currency,
    }


def snapshot_out(snapshot: dict, settings: Settings) -> dict:
    data = dict(snapshot)
    image_path = data.pop("image_path", None)
    data["image_url"] = media_url(image_path, settings)
    data.setdefault("category_name", CATEGORY_NAMES.get(data.get("category_slug", ""), ""))
    data.setdefault("is_owned", data.get("source_type") == "real")
    return data


def clothing_item_out(item: ClothingItem, settings: Settings) -> dict:
    return {
        "id": item.id,
        "name": item.name,
        "category_slug": item.category_slug,
        "category_name": CATEGORY_NAMES.get(item.category_slug, item.category_slug.title()),
        "category_icon": CATEGORY_ICONS.get(item.category_slug, "👕"),
        "image_url": media_url(item.image_path, settings),
        "color_name": item.color_name,
        "color_hex": item.color_hex,
        "pattern": item.pattern,
        "seasons": list(item.seasons or []),
        "style_tags": list(item.style_tags or []),
        "formality": item.formality,
        "source_type": item.source_type,
        "is_owned": item.source_type == "real",
        "brand": item.brand,
        "price": item.price,
        "currency": item.currency,
        "product_url": item.product_url,
        "notes": item.notes,
        "catalog_item_id": item.catalog_item_id,
        "is_archived": item.is_archived,
        "created_at": item.created_at,
        "updated_at": item.updated_at,
    }


def catalog_item_out(item: CatalogItem, settings: Settings) -> dict:
    return {
        "id": item.id,
        "external_id": item.external_id,
        "brand": item.brand,
        "title": item.title,
        "description": item.description,
        "category_slug": item.category_slug,
        "category_name": CATEGORY_NAMES.get(item.category_slug, item.category_slug.title()),
        "image_url": media_url(item.image_path, settings),
        "color_name": item.color_name,
        "color_hex": item.color_hex,
        "pattern": item.pattern,
        "seasons": list(item.seasons or []),
        "style_tags": list(item.style_tags or []),
        "formality": item.formality,
        "price": item.price,
        "currency": item.currency,
        "product_url": item.product_url,
        "availability": item.available,
    }


def weather_context_payload(payload: dict | None) -> dict:
    payload = payload or {}
    return {
        "location_name": payload.get("location_name"),
        "temperature_c": payload.get("temperature_c"),
        "feels_like_c": payload.get("feels_like_c"),
        "condition": payload.get("condition"),
        "precipitation_chance": payload.get("precipitation_chance"),
        "is_day": payload.get("is_day"),
        "season": payload.get("season"),
        "summary": payload.get("summary"),
        "source": payload.get("source"),
        "planned_time": payload.get("planned_time"),
    }


def outfit_out(outfit: Outfit, settings: Settings) -> dict:
    items = []
    for outfit_item in sorted(outfit.items, key=lambda entry: entry.position):
        items.append(
            {
                "slot": outfit_item.slot,
                "position": outfit_item.position,
                "item": snapshot_out(outfit_item.snapshot, settings),
            }
        )
    return {
        "id": outfit.id,
        "name": outfit.name,
        "occasion": outfit.occasion,
        "style": outfit.style,
        "formality_target": outfit.formality_target,
        "score": round(outfit.score, 4),
        "explanation": outfit.explanation,
        "weather": weather_context_payload(outfit.weather),
        "items": items,
        "preview_image_url": media_url(outfit.preview_path, settings),
        "is_saved": outfit.is_saved,
        "source": outfit.source,
        "created_at": outfit.created_at,
    }
