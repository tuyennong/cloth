"""Profile, measurements and preferences."""

from __future__ import annotations

from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session

from app.api.v1.deps import get_current_user
from app.core.config import get_settings
from app.database.session import get_db
from app.models import User
from app.schemas.profile import (
    MeasurementsIn,
    MeasurementsOut,
    PreferencesIn,
    PreferencesOut,
    ProfileOut,
    ProfileUpdate,
)
from app.services import profile_service

router = APIRouter(prefix="/profile", tags=["profile"])

MINOR_GROUPS = {"baby", "primary_school", "middle_school", "high_school"}


@router.get("", response_model=ProfileOut)
def get_profile(user: User = Depends(get_current_user)):
    return profile_service.profile_out(user.profile, user.preferences, user.measurements, get_settings())


@router.put("", response_model=ProfileOut)
def update_profile(
    payload: ProfileUpdate,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    profile = user.profile
    data = payload.model_dump(exclude_unset=True)
    for field, value in data.items():
        setattr(profile, field, value)

    if profile.age_group in MINOR_GROUPS:
        # Minors keep explicit guardian consent state; never silently enable sharing.
        profile.guardian_consent = bool(profile.guardian_consent)
    db.add(profile)
    db.commit()
    db.refresh(user)
    return profile_service.profile_out(profile, user.preferences, user.measurements, get_settings())


@router.put("/measurements", response_model=MeasurementsOut)
def update_measurements(
    payload: MeasurementsIn,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    measurements = user.measurements
    for field, value in payload.model_dump().items():
        setattr(measurements, field, value)
    db.add(measurements)
    db.commit()
    db.refresh(measurements)
    return profile_service.measurements_out(measurements)


@router.get("/preferences", response_model=PreferencesOut)
def get_preferences(user: User = Depends(get_current_user)):
    return profile_service.preferences_out(user.preferences)


@router.put("/preferences", response_model=PreferencesOut)
def update_preferences(
    payload: PreferencesIn,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    preferences = user.preferences
    for field, value in payload.model_dump().items():
        setattr(preferences, field, value)
    db.add(preferences)
    db.commit()
    db.refresh(preferences)
    return profile_service.preferences_out(preferences)
