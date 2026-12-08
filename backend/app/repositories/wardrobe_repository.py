"""Wardrobe queries. Every function is scoped by ``user_id``."""

from __future__ import annotations

from sqlalchemy import func, or_, select
from sqlalchemy.orm import Session, joinedload, selectinload

from app.models import ClothingCategory, ClothingItem, Wardrobe


def get_or_create_wardrobe(db: Session, user_id: str) -> Wardrobe:
    wardrobe = db.scalar(select(Wardrobe).where(Wardrobe.user_id == user_id))
    if wardrobe is None:
        wardrobe = Wardrobe(user_id=user_id)
        db.add(wardrobe)
        db.commit()
        db.refresh(wardrobe)
    return wardrobe


def list_categories(db: Session) -> list[ClothingCategory]:
    return list(db.scalars(select(ClothingCategory).order_by(ClothingCategory.sort_order)))


def get_category(db: Session, slug: str) -> ClothingCategory | None:
    return db.scalar(select(ClothingCategory).where(ClothingCategory.slug == slug))


def list_items(
    db: Session,
    user_id: str,
    category: str | None = None,
    search: str | None = None,
    source_type: str | None = None,
    include_archived: bool = False,
    limit: int = 100,
    offset: int = 0,
) -> tuple[list[ClothingItem], int]:
    stmt = select(ClothingItem).where(ClothingItem.user_id == user_id)
    if not include_archived:
        stmt = stmt.where(ClothingItem.is_archived.is_(False))
    if category:
        stmt = stmt.where(ClothingItem.category_slug == category)
    if source_type:
        stmt = stmt.where(ClothingItem.source_type == source_type)
    if search:
        term = f"%{search.strip().lower()}%"
        stmt = stmt.where(
            or_(
                func.lower(ClothingItem.name).like(term),
                func.lower(ClothingItem.color_name).like(term),
                func.lower(ClothingItem.pattern).like(term),
                func.lower(func.coalesce(ClothingItem.brand, "")).like(term),
                func.lower(func.coalesce(ClothingItem.notes, "")).like(term),
                func.lower(func.coalesce(ClothingItem.style_tags, "")).like(term),
            )
        )
    total = db.scalar(select(func.count()).select_from(stmt.subquery())) or 0
    stmt = stmt.options(joinedload(ClothingItem.category), joinedload(ClothingItem.catalog_item))
    stmt = stmt.order_by(ClothingItem.created_at.desc()).limit(limit).offset(offset)
    return list(db.scalars(stmt)), total


def wardrobe_summary(db: Session, user_id: str) -> dict:
    rows = db.execute(
        select(ClothingItem.category_slug, func.count())
        .where(ClothingItem.user_id == user_id, ClothingItem.is_archived.is_(False))
        .group_by(ClothingItem.category_slug)
    ).all()
    by_category = {row[0]: row[1] for row in rows}
    owned = db.scalar(
        select(func.count()).where(ClothingItem.user_id == user_id, ClothingItem.source_type == "real")
    ) or 0
    catalog = db.scalar(
        select(func.count()).where(ClothingItem.user_id == user_id, ClothingItem.source_type == "catalog")
    ) or 0
    total = db.scalar(
        select(func.count()).where(ClothingItem.user_id == user_id, ClothingItem.is_archived.is_(False))
    ) or 0
    return {"total": total, "owned": owned, "catalog": catalog, "by_category": by_category}


def get_item(db: Session, user_id: str, item_id: str) -> ClothingItem | None:
    return db.scalar(
        select(ClothingItem)
        .where(ClothingItem.id == item_id, ClothingItem.user_id == user_id)
        .options(joinedload(ClothingItem.category), joinedload(ClothingItem.catalog_item))
    )


def all_items_for_styling(db: Session, user_id: str) -> list[ClothingItem]:
    stmt = (
        select(ClothingItem)
        .where(ClothingItem.user_id == user_id, ClothingItem.is_archived.is_(False))
        .options(joinedload(ClothingItem.category))
    )
    return list(db.scalars(stmt))


def items_by_ids(db: Session, user_id: str, item_ids: list[str]) -> list[ClothingItem]:
    if not item_ids:
        return []
    stmt = (
        select(ClothingItem)
        .where(ClothingItem.user_id == user_id, ClothingItem.id.in_(item_ids))
        .options(joinedload(ClothingItem.category))
    )
    found = {item.id: item for item in db.scalars(stmt)}
    return [found[item_id] for item_id in item_ids if item_id in found]
