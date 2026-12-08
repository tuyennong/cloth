from __future__ import annotations

from datetime import datetime

from pydantic import BaseModel, Field, model_validator

from app.schemas.stylist import OutfitOut


class FavoriteCreate(BaseModel):
    kind: str = Field(default="outfit", pattern="^(outfit|tryon)$")
    outfit_id: str | None = None
    tryon_result_id: str | None = None

    @model_validator(mode="after")
    def target_matches_kind(self) -> "FavoriteCreate":
        if self.kind == "outfit" and not self.outfit_id:
            raise ValueError("outfit_id is required for outfit favorites")
        if self.kind == "tryon" and not self.tryon_result_id:
            raise ValueError("tryon_result_id is required for try-on favorites")
        return self


class FavoriteOut(BaseModel):
    id: str
    kind: str
    outfit_id: str | None
    tryon_result_id: str | None
    created_at: datetime


class SavedTryOnOut(BaseModel):
    result_id: str
    session_id: str
    image_url: str
    created_at: datetime


class CollectionOut(BaseModel):
    saved_outfits: list[OutfitOut]
    tryon_results: list[SavedTryOnOut]
    favorites: list[FavoriteOut]
    counts: dict
