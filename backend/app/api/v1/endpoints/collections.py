"""Saved outfits, saved try-on results and favorites."""

from __future__ import annotations

from fastapi import APIRouter, Depends, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.api.v1.deps import get_current_user
from app.core.config import get_settings
from app.core.errors import NotFoundError
from app.database.session import get_db
from app.models import Favorite, User
from app.repositories import (
    favorite_repository,
    outfit_repository,
    tryon_repository,
)
from app.schemas.collection import CollectionOut, FavoriteCreate, FavoriteOut
from app.schemas.common import ApiMessage
from app.services import serializers

router = APIRouter(prefix="/collections", tags=["collections"])


@router.get("", response_model=CollectionOut)
def get_collections(
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    settings = get_settings()
    saved_outfits = outfit_repository.list_saved_outfits(db, user.id)
    saved_results = tryon_repository.saved_results(db, user.id)
    favorites = favorite_repository.list_favorites(db, user.id)

    return {
        "saved_outfits": [serializers.outfit_out(outfit, settings) for outfit in saved_outfits],
        "tryon_results": [
            {
                "result_id": result.id,
                "session_id": result.session_id,
                "image_url": serializers.media_url(result.image_path, settings),
                "created_at": result.created_at,
            }
            for result in saved_results
        ],
        "favorites": [
            {
                "id": favorite.id,
                "kind": favorite.kind,
                "outfit_id": favorite.outfit_id,
                "tryon_result_id": favorite.tryon_result_id,
                "created_at": favorite.created_at,
            }
            for favorite in favorites
        ],
        "counts": {
            "outfits": len(saved_outfits),
            "tryon_results": len(saved_results),
            "favorites": len(favorites),
        },
    }


@router.post("/favorites", response_model=FavoriteOut, status_code=status.HTTP_201_CREATED)
def add_favorite(
    payload: FavoriteCreate,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    if payload.kind == "outfit":
        outfit = outfit_repository.get_outfit(db, user.id, payload.outfit_id or "")
        if outfit is None:
            raise NotFoundError("Outfit not found")
        existing = favorite_repository.find_outfit_favorite(db, user.id, outfit.id)
        if existing:
            outfit.is_saved = True
            db.add(outfit)
            db.commit()
            return {
                "id": existing.id,
                "kind": existing.kind,
                "outfit_id": existing.outfit_id,
                "tryon_result_id": existing.tryon_result_id,
                "created_at": existing.created_at,
            }
        outfit.is_saved = True
        db.add(outfit)
        favorite = Favorite(user_id=user.id, kind="outfit", outfit_id=outfit.id)
    else:
        result = favorite_repository.owned_result(db, user.id, payload.tryon_result_id or "")
        if result is None:
            raise NotFoundError("Try-on result not found")
        existing = favorite_repository.find_result_favorite(db, user.id, result.id)
        if existing:
            result.is_saved = True
            db.add(result)
            db.commit()
            return {
                "id": existing.id,
                "kind": existing.kind,
                "outfit_id": existing.outfit_id,
                "tryon_result_id": existing.tryon_result_id,
                "created_at": existing.created_at,
            }
        result.is_saved = True
        db.add(result)
        favorite = Favorite(user_id=user.id, kind="tryon", tryon_result_id=result.id)

    db.add(favorite)
    db.commit()
    db.refresh(favorite)
    return {
        "id": favorite.id,
        "kind": favorite.kind,
        "outfit_id": favorite.outfit_id,
        "tryon_result_id": favorite.tryon_result_id,
        "created_at": favorite.created_at,
    }


@router.delete("/favorites/{favorite_id}", response_model=ApiMessage)
def remove_favorite(
    favorite_id: str,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    favorite = db.scalar(
        select(Favorite).where(Favorite.id == favorite_id, Favorite.user_id == user.id)
    )
    if favorite is None:
        raise NotFoundError("Favorite not found")

    if favorite.kind == "outfit" and favorite.outfit_id:
        outfit = outfit_repository.get_outfit(db, user.id, favorite.outfit_id)
        if outfit:
            outfit.is_saved = False
            db.add(outfit)
    if favorite.kind == "tryon" and favorite.tryon_result_id:
        result = favorite_repository.owned_result(db, user.id, favorite.tryon_result_id)
        if result:
            result.is_saved = False
            db.add(result)

    db.delete(favorite)
    db.commit()
    return {"message": "Removed from saved items."}
