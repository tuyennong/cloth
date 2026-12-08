"""Catalog search queries."""

from __future__ import annotations

from sqlalchemy import func, or_, select
from sqlalchemy.orm import Session

from app.models import CatalogItem


def search(
    db: Session,
    query: str | None = None,
    category: str | None = None,
    color: str | None = None,
    style: str | None = None,
    max_price: float | None = None,
    limit: int = 30,
    offset: int = 0,
) -> tuple[list[CatalogItem], int]:
    stmt = select(CatalogItem).where(CatalogItem.available.is_(True))
    if category:
        stmt = stmt.where(CatalogItem.category_slug == category)
    if color:
        stmt = stmt.where(func.lower(CatalogItem.color_name) == color.strip().lower())
    if max_price is not None:
        stmt = stmt.where(CatalogItem.price <= max_price)
    if style:
        stmt = stmt.where(func.lower(func.coalesce(CatalogItem.style_tags, "")).like(f"%{style.strip().lower()}%"))
    if query:
        term = f"%{query.strip().lower()}%"
        stmt = stmt.where(
            or_(
                func.lower(CatalogItem.title).like(term),
                func.lower(CatalogItem.brand).like(term),
                func.lower(CatalogItem.color_name).like(term),
                func.lower(CatalogItem.category_slug).like(term),
                func.lower(func.coalesce(CatalogItem.description, "")).like(term),
                func.lower(func.coalesce(CatalogItem.style_tags, "")).like(term),
            )
        )
    total = db.scalar(select(func.count()).select_from(stmt.subquery())) or 0
    stmt = stmt.order_by(CatalogItem.brand, CatalogItem.title).limit(limit).offset(offset)
    return list(db.scalars(stmt)), total


def get(db: Session, item_id: str) -> CatalogItem | None:
    return db.scalar(select(CatalogItem).where(CatalogItem.id == item_id))


def list_all(db: Session) -> list[CatalogItem]:
    return list(db.scalars(select(CatalogItem).where(CatalogItem.available.is_(True))))
