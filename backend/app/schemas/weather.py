from __future__ import annotations

from datetime import datetime

from pydantic import BaseModel, Field


class HourlyPoint(BaseModel):
    time: datetime
    temperature_c: float
    condition: str
    condition_code: str
    precipitation_chance: int
    is_day: bool


class DailyPoint(BaseModel):
    date: str
    min_c: float
    max_c: float
    condition: str
    condition_code: str
    precipitation_chance: int


class WeatherOut(BaseModel):
    location_name: str
    latitude: float
    longitude: float
    temperature_c: float
    feels_like_c: float
    condition: str
    condition_code: str
    humidity: int
    wind_kph: float
    precipitation_chance: int
    is_day: bool
    season: str
    summary: str
    source: str
    fetched_at: datetime
    planned_time: datetime | None = None
    hourly: list[HourlyPoint] = Field(default_factory=list)
    daily: list[DailyPoint] = Field(default_factory=list)
