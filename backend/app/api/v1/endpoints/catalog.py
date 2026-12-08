"""Authorized mock catalog browsing and saving catalog pieces to the wardrobe."""

from __future__ import annotations

from fastapi import APIRouter, Depends, Query, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.api.v1.deps import get_current_user
from app.core.config import get_settings
from app.core.errors import AppError, NotFoundError
from app.database.session import get_db
from app.models import ClothingItem, User
from app.repositories import catalog_repository, wardrobe_repository
from app.schemas.common import CatalogItemOut, CatalogSearchOut, ClothingItemOut
from app.services import serializers

router = APIRouter(prefix="/catalog", tags=["catalog"])


@router.get("/search", response_model=CatalogSearchOut)
def search_catalog(
    q: str | None = Query(default=None, max_length=80),
    category: str | None = Query(default=None),
    color: str | None = Query(default=None, max_length=40),
    style: str | None = Query(default=None, max_length=32),
    max_price: float | None = Query(default=None, ge=0),
    limit: int = Query(default=30, ge=1, le=100),
    offset: int = Query(default=0, ge=0),
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    items, total = catalog_repository.search(
        db,
        query=q,
        category=category,
        color=color,
        style=style,
        max_price=max_price,
        limit=limit,
        offset=offset,
    )
    settings = get_settings()
    return {
        "items": [serializers.catalog_item_out(item, settings) for item in items],
        "total": total,
        "query": q or "",
    }


@router.get("/items/{item_id}", response_model=CatalogItemOut)
def get_catalog_item(item_id: str, db: Session = Depends(get_db)):
    item = catalog_repository.get(db, item_id)
    if item is None:
        raise NotFoundError("Catalog item not found")
    return serializers.catalog_item_out(item, get_settings())


@router.post("/items/{item_id}/save", response_model=ClothingItemOut, status_code=status.HTTP_201_CREATED)
def save_catalog_item(
    item_id: str,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    catalog_item = catalog_repository.get(db, item_id)
    if catalog_item is None:
        raise NotFoundError("Catalog item not found")
    if not catalog_item.available:
        raise AppError(status.HTTP_409_CONFLICT, "ITEM_UNAVAILABLE", "This catalog item is no longer available.")

    existing = db.scalar(
        select(ClothingItem).where(
            ClothingItem.user_id == user.id,
            ClothingItem.catalog_item_id == catalog_item.id,
        )
    )
    if existing:
        return serializers.clothing_item_out(existing, get_settings())

    wardrobe = wardrobe_repository.get_or_create_wardrobe(db, user.id)
    item = ClothingItem(
        user_id=user.id,
        wardrobe_id=wardrobe.id,
        category_slug=catalog_item.category_slug,
        catalog_item_id=catalog_item.id,
        name=catalog_item.title,
        image_path=catalog_item.image_path,
        color_name=catalog_item.color_name,
        color_hex=catalog_item.color_hex,
        pattern=catalog_item.pattern,
        seasons=list(catalog_item.seasons or []),
        style_tags=list(catalog_item.style_tags or []),
        formality=catalog_item.formality,
        source_type="catalog",
        brand=catalog_item.brand,
        price=catalog_item.price,
        currency=catalog_item.currency,
        product_url=catalog_item.product_url,
        notes="Saved from the virtual catalog — not owned yet.",
    )
    db.add(item)
    db.commit()
    db.refresh(item)
    return serializers.clothing_item_out(item, get_settings())
