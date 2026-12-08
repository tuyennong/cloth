"""AI Stylist endpoints."""

from __future__ import annotations

from fastapi import APIRouter, Depends, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.api.v1.deps import get_current_user
from app.core.config import get_settings
from app.core.errors import NotFoundError
from app.database.session import get_db
from app.models import Recommendation, User
from app.repositories import outfit_repository
from app.schemas.common import ApiMessage
from app.schemas.stylist import (
    FeedbackRequest,
    GenerateRequest,
    GenerateResponse,
    OutfitListOut,
    ReplaceItemRequest,
    ReplaceItemResponse,
)
from app.services import serializers, stylist_service

router = APIRouter(prefix="/stylist", tags=["stylist"])


@router.get("/outfits", response_model=OutfitListOut)
def list_outfits(
    limit: int = 12,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    outfits = outfit_repository.list_recent_outfits(db, user.id, limit=max(1, min(limit, 50)))
    settings = get_settings()
    return {"outfits": [serializers.outfit_out(outfit, settings) for outfit in outfits], "total": len(outfits)}


@router.post("/generate", response_model=GenerateResponse)
def generate_outfits(
    payload: GenerateRequest,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    return stylist_service.generate(db, user, payload)


@router.post("/replace-item", response_model=ReplaceItemResponse)
def replace_item(
    payload: ReplaceItemRequest,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    return stylist_service.replace_item(db, user, payload)


@router.post("/recommendations/{recommendation_id}/feedback", response_model=ApiMessage)
def recommendation_feedback(
    recommendation_id: str,
    payload: FeedbackRequest,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    recommendation = db.scalar(
        select(Recommendation).where(
            Recommendation.id == recommendation_id, Recommendation.user_id == user.id
        )
    )
    if recommendation is None:
        raise NotFoundError("Recommendation not found")
    recommendation.feedback = payload.feedback
    db.add(recommendation)
    db.commit()
    return {"message": "Thanks — your feedback helps tune future recommendations."}


@router.post("/outfits/{outfit_id}/save", status_code=status.HTTP_200_OK)
def save_outfit(
    outfit_id: str,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    outfit = outfit_repository.get_outfit(db, user.id, outfit_id)
    if not outfit:
        raise NotFoundError("Outfit not found")
    outfit_repository.set_saved(db, outfit, True)
    return {"message": "Outfit saved to your collection.", "outfit_id": outfit.id}
