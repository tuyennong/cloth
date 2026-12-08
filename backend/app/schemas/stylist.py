from __future__ import annotations

from datetime import datetime

from pydantic import BaseModel, Field, model_validator

from app.schemas.common import ItemSnapshot


class WeatherContext(BaseModel):
    location_name: str | None = None
    temperature_c: float | None = None
    feels_like_c: float | None = None
    condition: str | None = None
    precipitation_chance: int | None = None
    is_day: bool | None = None
    season: str | None = None
    summary: str | None = None
    source: str | None = None
    planned_time: datetime | None = None


class GenerateRequest(BaseModel):
    occasion: str = Field(default="everyday", min_length=2, max_length=32)
    style: str | None = Field(default=None, max_length=32)
    formality: int | None = Field(default=None, ge=1, le=5)
    planned_time: datetime | None = None
    location: str | None = Field(default=None, max_length=120)
    latitude: float | None = Field(default=None, ge=-90, le=90)
    longitude: float | None = Field(default=None, ge=-180, le=180)
    include_catalog: bool | None = None
    count: int = Field(default=6, ge=5, le=10)


class OutfitItemOut(BaseModel):
    slot: str
    position: int
    item: ItemSnapshot


class OutfitOut(BaseModel):
    id: str
    name: str
    occasion: str
    style: str
    formality_target: int
    score: float
    explanation: str | None
    weather: WeatherContext
    items: list[OutfitItemOut]
    preview_image_url: str | None = None
    is_saved: bool
    source: str
    created_at: datetime


class ScoreReason(BaseModel):
    factor: str
    label: str
    score: float
    weight: float
    detail: str


class RecommendationOut(BaseModel):
    id: str
    rank: int
    score: float
    explanation: str
    reasons: list[ScoreReason]
    outfit: OutfitOut


class GenerateContext(BaseModel):
    occasion: str
    style: str
    formality_target: int
    include_catalog: bool
    planned_time: datetime | None
    weather: WeatherContext
    wardrobe_items_considered: int
    catalog_items_considered: int
    diversity_rule: str


class GenerateResponse(BaseModel):
    recommendations: list[RecommendationOut]
    context: GenerateContext
    generated_at: datetime
    disclaimer: str
    notice: str | None = None


class ReplaceItemRequest(BaseModel):
    recommendation_id: str | None = None
    outfit_id: str | None = None
    slot: str = Field(min_length=3, max_length=16)
    include_catalog: bool | None = None
    limit: int = Field(default=6, ge=1, le=12)
    replacement_item_id: str | None = None

    @model_validator(mode="after")
    def exactly_one_target(self) -> "ReplaceItemRequest":
        if bool(self.recommendation_id) == bool(self.outfit_id):
            raise ValueError("Provide exactly one of recommendation_id or outfit_id")
        return self


class ReplaceOption(BaseModel):
    item: ItemSnapshot
    score: float
    reason: str


class ReplaceItemResponse(BaseModel):
    slot: str
    options: list[ReplaceOption]
    updated_outfit: OutfitOut | None = None
    disclaimer: str


class OutfitListOut(BaseModel):
    outfits: list[OutfitOut]
    total: int


class FeedbackRequest(BaseModel):
    feedback: str = Field(pattern="^(like|dislike)$")
