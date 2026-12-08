"""Outfit persistence helpers."""

from __future__ import annotations

from sqlalchemy import select
from sqlalchemy.orm import Session, selectinload

from app.models import Outfit, OutfitItem


def create_outfit(
    db: Session,
    user_id: str,
    name: str,
    occasion: str,
    style: str,
    formality_target: int,
    explanation: str | None,
    score: float,
    weather: dict,
    items: list[dict],
    source: str = "stylist",
) -> Outfit:
    """``items`` entries: {slot, snapshot, clothing_item_id?, catalog_item_id?}."""

    outfit = Outfit(
        user_id=user_id,
        name=name,
        occasion=occasion,
        style=style,
        formality_target=formality_target,
        explanation=explanation,
        score=score,
        weather=weather,
        source=source,
    )
    db.add(outfit)
    db.flush()
    for position, entry in enumerate(items):
        db.add(
            OutfitItem(
                outfit_id=outfit.id,
                slot=entry["slot"],
                position=position,
                clothing_item_id=entry.get("clothing_item_id"),
                catalog_item_id=entry.get("catalog_item_id"),
                snapshot=entry["snapshot"],
            )
        )
    db.commit()
    db.refresh(outfit)
    return outfit


def get_outfit(db: Session, user_id: str, outfit_id: str) -> Outfit | None:
    return db.scalar(
        select(Outfit)
        .where(Outfit.id == outfit_id, Outfit.user_id == user_id)
        .options(selectinload(Outfit.items))
    )


def list_saved_outfits(db: Session, user_id: str, limit: int = 50) -> list[Outfit]:
    return list(
        db.scalars(
            select(Outfit)
            .where(Outfit.user_id == user_id, Outfit.is_saved.is_(True))
            .options(selectinload(Outfit.items))
            .order_by(Outfit.updated_at.desc())
            .limit(limit)
        )
    )


def list_recent_outfits(db: Session, user_id: str, limit: int = 12) -> list[Outfit]:
    return list(
        db.scalars(
            select(Outfit)
            .where(Outfit.user_id == user_id)
            .options(selectinload(Outfit.items))
            .order_by(Outfit.created_at.desc())
            .limit(limit)
        )
    )


def set_saved(db: Session, outfit: Outfit, is_saved: bool) -> Outfit:
    outfit.is_saved = is_saved
    db.add(outfit)
    db.commit()
    db.refresh(outfit)
    return outfit
