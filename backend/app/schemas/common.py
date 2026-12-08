from __future__ import annotations

from datetime import datetime
from typing import Literal

from pydantic import BaseModel, ConfigDict, Field, model_validator

AgeGroup = Literal[
    "baby", "primary_school", "middle_school", "high_school", "young_adult", "middle_age", "senior"
]
SourceType = Literal["real", "catalog", "virtual"]


class ApiMessage(BaseModel):
    message: str


class CategoryOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    slug: str
    name: str
    icon: str
    sort_order: int
    supports_outer_layer: bool


class ImageUploadOut(BaseModel):
    path: str
    image_url: str
    width: int
    height: int
    format: str
    size_bytes: int


class MetaOut(BaseModel):
    age_groups: list[dict]
    occasions: list[dict]
    styles: list[str]
    colors: list[dict]
    categories: list[CategoryOut]
    formality_levels: list[dict]
    disclaimer: str


class ErrorBody(BaseModel):
    code: str
    message: str
    details: dict = Field(default_factory=dict)


class HealthOut(BaseModel):
    status: str
    version: str
    environment: str
    time: datetime
    demo_mode: bool
    weather_provider: str
    tryon_provider: str


class Pagination(BaseModel):
    total: int
    limit: int
    offset: int


class ItemSnapshot(BaseModel):
    id: str
    name: str
    category_slug: str
    category_name: str = ""
    image_url: str | None = None
    color_name: str = "neutral"
    color_hex: str = "#D8D2CE"
    formality: int = 3
    style_tags: list[str] = Field(default_factory=list)
    source_type: str = "real"
    is_owned: bool = True
    brand: str | None = None
    price: float | None = None
    currency: str = "USD"


class ClothingItemCreate(BaseModel):
    name: str = Field(min_length=1, max_length=120)
    category_slug: str = Field(min_length=1, max_length=32)
    image_path: str | None = None
    color_name: str = Field(default="neutral", max_length=40)
    color_hex: str = Field(default="#D8D2CE", max_length=9)
    pattern: str = Field(default="solid", max_length=32)
    seasons: list[str] = Field(default_factory=lambda: ["spring", "summer", "autumn", "winter"])
    style_tags: list[str] = Field(default_factory=list)
    formality: int = Field(default=3, ge=1, le=5)
    source_type: SourceType = "real"
    brand: str | None = Field(default=None, max_length=80)
    price: float | None = Field(default=None, ge=0)
    currency: str = Field(default="USD", max_length=8)
    product_url: str | None = Field(default=None, max_length=500)
    notes: str | None = Field(default=None, max_length=1000)
    catalog_item_id: str | None = None

    @model_validator(mode="after")
    def catalog_requires_reference(self) -> "ClothingItemCreate":
        if self.source_type == "catalog" and not self.catalog_item_id:
            raise ValueError("source_type 'catalog' requires catalog_item_id")
        return self


class ClothingItemUpdate(BaseModel):
    name: str | None = Field(default=None, min_length=1, max_length=120)
    category_slug: str | None = Field(default=None, max_length=32)
    image_path: str | None = None
    color_name: str | None = Field(default=None, max_length=40)
    color_hex: str | None = Field(default=None, max_length=9)
    pattern: str | None = Field(default=None, max_length=32)
    seasons: list[str] | None = None
    style_tags: list[str] | None = None
    formality: int | None = Field(default=None, ge=1, le=5)
    source_type: SourceType | None = None
    brand: str | None = Field(default=None, max_length=80)
    price: float | None = Field(default=None, ge=0)
    currency: str | None = Field(default=None, max_length=8)
    product_url: str | None = Field(default=None, max_length=500)
    notes: str | None = Field(default=None, max_length=1000)
    is_archived: bool | None = None


class ClothingItemOut(BaseModel):
    id: str
    name: str
    category_slug: str
    category_name: str
    category_icon: str
    image_url: str | None
    color_name: str
    color_hex: str
    pattern: str
    seasons: list[str]
    style_tags: list[str]
    formality: int
    source_type: str
    is_owned: bool
    brand: str | None
    price: float | None
    currency: str
    product_url: str | None
    notes: str | None
    catalog_item_id: str | None
    is_archived: bool
    created_at: datetime
    updated_at: datetime


class WardrobeListOut(BaseModel):
    items: list[ClothingItemOut]
    total: int
    limit: int
    offset: int
    summary: dict


class CatalogItemOut(BaseModel):
    id: str
    external_id: str
    brand: str
    title: str
    description: str | None
    category_slug: str
    category_name: str
    image_url: str | None
    color_name: str
    color_hex: str
    pattern: str
    seasons: list[str]
    style_tags: list[str]
    formality: int
    price: float
    currency: str
    product_url: str | None
    availability: bool


class CatalogSearchOut(BaseModel):
    items: list[CatalogItemOut]
    total: int
    query: str
