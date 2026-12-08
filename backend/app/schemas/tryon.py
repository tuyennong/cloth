from __future__ import annotations

from datetime import datetime

from pydantic import BaseModel, Field, model_validator

from app.schemas.common import ItemSnapshot
from app.schemas.stylist import OutfitOut


class TryOnCreateRequest(BaseModel):
    outfit_id: str | None = None
    item_ids: list[str] = Field(default_factory=list, max_length=8)
    person_image_path: str | None = Field(default=None, max_length=255)
    consent: bool
    provider: str | None = Field(default=None, max_length=32)

    @model_validator(mode="after")
    def needs_a_garment(self) -> "TryOnCreateRequest":
        if not self.outfit_id and not self.item_ids:
            raise ValueError("Choose an outfit or at least one garment")
        if not self.consent:
            raise ValueError("Consent is required to generate a try-on image")
        return self


class TryOnResultOut(BaseModel):
    id: str
    image_url: str
    is_saved: bool
    created_at: datetime


class TryOnSessionOut(BaseModel):
    id: str
    status: str
    provider: str
    person_image_url: str
    quality: dict
    error_message: str | None
    garment_items: list[ItemSnapshot]
    outfit: OutfitOut | None
    results: list[TryOnResultOut]
    created_at: datetime
    updated_at: datetime
    started_at: datetime | None
    completed_at: datetime | None
    disclaimer: str


class TryOnSessionListOut(BaseModel):
    sessions: list[TryOnSessionOut]
    total: int


class TryOnResultSaveRequest(BaseModel):
    is_saved: bool = True
