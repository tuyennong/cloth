"""Weather endpoints with location fallback and planned-outing support."""

from __future__ import annotations

from datetime import datetime

from fastapi import APIRouter, Depends, Query
from sqlalchemy.orm import Session

from app.api.v1.deps import get_current_user
from app.database.session import get_db
from app.models import User
from app.schemas.weather import WeatherOut
from app.services import weather_service

router = APIRouter(prefix="/weather", tags=["weather"])


@router.get("/current", response_model=WeatherOut)
def current_weather(
    location: str | None = Query(default=None, max_length=120),
    latitude: float | None = Query(default=None, ge=-90, le=90),
    longitude: float | None = Query(default=None, ge=-180, le=180),
    planned_time: datetime | None = Query(default=None),
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    payload = weather_service.get_weather(
        db,
        user_id=user.id,
        location_name=location or user.profile.location_name,
        latitude=latitude if latitude is not None else user.profile.latitude,
        longitude=longitude if longitude is not None else user.profile.longitude,
        planned_time=planned_time,
    )
    return payload


@router.get("/forecast", response_model=WeatherOut)
def forecast(
    location: str | None = Query(default=None, max_length=120),
    latitude: float | None = Query(default=None, ge=-90, le=90),
    longitude: float | None = Query(default=None, ge=-180, le=180),
    planned_time: datetime | None = Query(default=None),
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    payload = weather_service.get_weather(
        db,
        user_id=user.id,
        location_name=location or user.profile.location_name,
        latitude=latitude if latitude is not None else user.profile.latitude,
        longitude=longitude if longitude is not None else user.profile.longitude,
        planned_time=planned_time,
    )
    return payload
