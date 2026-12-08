from __future__ import annotations

from datetime import datetime

from pydantic import BaseModel, ConfigDict, Field

from app.schemas.common import AgeGroup


class MeasurementsBase(BaseModel):
    height_cm: int | None = Field(default=None, ge=80, le=250)
    weight_kg: float | None = Field(default=None, ge=20, le=300)
    chest_cm: float | None = Field(default=None, ge=40, le=200)
    waist_cm: float | None = Field(default=None, ge=40, le=200)
    hips_cm: float | None = Field(default=None, ge=40, le=200)
    inseam_cm: float | None = Field(default=None, ge=30, le=120)
    shoe_size: float | None = Field(default=None, ge=10, le=60)
    preferred_fit: str = Field(default="regular", pattern="^(slim|regular|relaxed|oversized)$")
    notes: str | None = Field(default=None, max_length=500)


class MeasurementsIn(MeasurementsBase):
    pass


class MeasurementsOut(MeasurementsBase):
    model_config = ConfigDict(from_attributes=True)

    updated_at: datetime


class PreferencesIn(BaseModel):
    styles: list[str] = Field(default_factory=list, max_length=12)
    favorite_colors: list[str] = Field(default_factory=list, max_length=12)
    avoid_colors: list[str] = Field(default_factory=list, max_length=12)
    preferred_formality: int = Field(default=3, ge=1, le=5)
    comfort_priority: int = Field(default=3, ge=1, le=5)
    include_catalog: bool = False


class PreferencesOut(PreferencesIn):
    model_config = ConfigDict(from_attributes=True)


class ProfileUpdate(BaseModel):
    display_name: str | None = Field(default=None, min_length=1, max_length=80)
    age_group: AgeGroup | None = None
    avatar_path: str | None = None
    location_name: str | None = Field(default=None, max_length=120)
    latitude: float | None = Field(default=None, ge=-90, le=90)
    longitude: float | None = Field(default=None, ge=-180, le=180)
    guardian_consent: bool | None = None
    onboarding_completed: bool | None = None


class ProfileOut(BaseModel):
    id: str
    display_name: str
    age_group: str
    avatar_url: str | None
    avatar_path: str | None = None
    location_name: str | None
    latitude: float | None
    longitude: float | None
    guardian_consent: bool
    onboarding_completed: bool
    measurements: MeasurementsOut | None
    preferences: PreferencesOut
    created_at: datetime
    updated_at: datetime


class UserOut(BaseModel):
    id: str
    is_guest: bool
    created_at: datetime
    profile: ProfileOut


class GuestSessionOut(BaseModel):
    user_id: str
    guest_token: str
    is_guest: bool
    demo_seeded: bool
    profile: ProfileOut
    disclaimer: str
