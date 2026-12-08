"""Favorite persistence helpers."""

from __future__ import annotations

from sqlalchemy import select
from sqlalchemy.orm import Session, selectinload

from app.models import Favorite, Outfit, TryOnResult, TryOnSession


def list_favorites(db: Session, user_id: str) -> list[Favorite]:
    return list(
        db.scalars(
            select(Favorite)
            .where(Favorite.user_id == user_id)
            .options(selectinload(Favorite.outfit).selectinload(Outfit.items))
            .order_by(Favorite.created_at.desc())
        )
    )


def find_outfit_favorite(db: Session, user_id: str, outfit_id: str) -> Favorite | None:
    return db.scalar(
        select(Favorite).where(
            Favorite.user_id == user_id, Favorite.kind == "outfit", Favorite.outfit_id == outfit_id
        )
    )


def find_result_favorite(db: Session, user_id: str, result_id: str) -> Favorite | None:
    return db.scalar(
        select(Favorite).where(
            Favorite.user_id == user_id,
            Favorite.kind == "tryon",
            Favorite.tryon_result_id == result_id,
        )
    )


def owned_result(db: Session, user_id: str, result_id: str) -> TryOnResult | None:
    return db.scalar(
        select(TryOnResult)
        .join(TryOnSession, TryOnSession.id == TryOnResult.session_id)
        .where(TryOnResult.id == result_id, TryOnSession.user_id == user_id)
    )
