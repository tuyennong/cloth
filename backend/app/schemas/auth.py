from __future__ import annotations

from pydantic import BaseModel, Field

from app.schemas.common import AgeGroup


class GuestCreateRequest(BaseModel):
    display_name: str | None = Field(default=None, max_length=80)
    seed_demo: bool | None = None
    age_group: AgeGroup | None = None
    styles: list[str] | None = Field(default=None, max_length=12)
    favorite_colors: list[str] | None = Field(default=None, max_length=12)
    location_name: str | None = Field(default=None, max_length=120)
    latitude: float | None = Field(default=None, ge=-90, le=90)
    longitude: float | None = Field(default=None, ge=-180, le=180)


class GuestLogoutOut(BaseModel):
    message: str
