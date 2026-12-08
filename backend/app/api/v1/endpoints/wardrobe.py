"""Wardrobe CRUD and category listing."""

from __future__ import annotations

from fastapi import APIRouter, Depends, Query, status
from sqlalchemy.orm import Session

from app.api.v1.deps import get_current_user
from app.core.config import get_settings
from app.core.errors import NotFoundError, ValidationAppError
from app.core.storage import get_storage
from app.database.session import get_db
from app.models import ClothingItem, User
from app.repositories import catalog_repository, wardrobe_repository
from app.schemas.common import CategoryOut, ClothingItemCreate, ClothingItemOut, ClothingItemUpdate, WardrobeListOut, ApiMessage
from app.services import serializers

router = APIRouter(prefix="/wardrobe", tags=["wardrobe"])


def _validate_category(db: Session, slug: str) -> None:
    if wardrobe_repository.get_category(db, slug) is None:
        raise ValidationAppError(
            f"Unknown category '{slug}'.",
            {"allowed": [category.slug for category in wardrobe_repository.list_categories(db)]},
        )


def _validate_image_path(user: User, path: str | None) -> str | None:
    if not path:
        return path
    if not path.startswith(f"wardrobe/{user.id}/") and not path.startswith(f"person/{user.id}/"):
        raise ValidationAppError("The image must be uploaded through the app for this profile.")
    if not get_storage().exists(path):
        raise ValidationAppError("The uploaded image could not be found.")
    return path


@router.get("/categories", response_model=list[CategoryOut])
def list_categories(db: Session = Depends(get_db)):
    return wardrobe_repository.list_categories(db)


@router.get("", response_model=WardrobeListOut)
def list_wardrobe(
    category: str | None = Query(default=None),
    search: str | None = Query(default=None, max_length=80),
    source_type: str | None = Query(default=None, pattern="^(real|catalog|virtual)$"),
    include_archived: bool = Query(default=False),
    limit: int = Query(default=100, ge=1, le=200),
    offset: int = Query(default=0, ge=0),
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    if category:
        _validate_category(db, category)
    items, total = wardrobe_repository.list_items(
        db,
        user.id,
        category=category,
        search=search,
        source_type=source_type,
        include_archived=include_archived,
        limit=limit,
        offset=offset,
    )
    settings = get_settings()
    return {
        "items": [serializers.clothing_item_out(item, settings) for item in items],
        "total": total,
        "limit": limit,
        "offset": offset,
        "summary": wardrobe_repository.wardrobe_summary(db, user.id),
    }


@router.post("/items", response_model=ClothingItemOut, status_code=status.HTTP_201_CREATED)
def create_item(
    payload: ClothingItemCreate,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    _validate_category(db, payload.category_slug)
    _validate_image_path(user, payload.image_path)

    if payload.catalog_item_id:
        catalog_item = catalog_repository.get(db, payload.catalog_item_id)
        if catalog_item is None:
            raise ValidationAppError("The catalog item could not be found.")

    wardrobe = wardrobe_repository.get_or_create_wardrobe(db, user.id)
    item = ClothingItem(
        user_id=user.id,
        wardrobe_id=wardrobe.id,
        **payload.model_dump(),
    )
    db.add(item)
    db.commit()
    db.refresh(item)
    return serializers.clothing_item_out(item, get_settings())


@router.get("/items/{item_id}", response_model=ClothingItemOut)
def get_item(item_id: str, user: User = Depends(get_current_user), db: Session = Depends(get_db)):
    item = wardrobe_repository.get_item(db, user.id, item_id)
    if item is None:
        raise NotFoundError("Wardrobe item not found")
    return serializers.clothing_item_out(item, get_settings())


@router.put("/items/{item_id}", response_model=ClothingItemOut)
def update_item(
    item_id: str,
    payload: ClothingItemUpdate,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    item = wardrobe_repository.get_item(db, user.id, item_id)
    if item is None:
        raise NotFoundError("Wardrobe item not found")

    data = payload.model_dump(exclude_unset=True)
    if "category_slug" in data and data["category_slug"]:
        _validate_category(db, data["category_slug"])
    if "image_path" in data:
        _validate_image_path(user, data["image_path"])
    for field, value in data.items():
        setattr(item, field, value)
    db.add(item)
    db.commit()
    db.refresh(item)
    return serializers.clothing_item_out(item, get_settings())


@router.delete("/items/{item_id}", response_model=ApiMessage)
def delete_item(item_id: str, user: User = Depends(get_current_user), db: Session = Depends(get_db)):
    item = wardrobe_repository.get_item(db, user.id, item_id)
    if item is None:
        raise NotFoundError("Wardrobe item not found")

    image_path = item.image_path
    db.delete(item)
    db.commit()

    # Only remove media that belongs to this user's private upload folder.
    if image_path and image_path.startswith(f"wardrobe/{user.id}/"):
        get_storage().delete(image_path)
    return {"message": "Wardrobe item deleted."}
