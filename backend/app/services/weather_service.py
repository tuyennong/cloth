"""Weather service with a deterministic mock provider and a real provider hook.

The prototype must work fully offline, so the default provider generates
believable, deterministic weather from location and date.  When
``WEATHER_PROVIDER=openweather`` and an API key are configured, live data is
fetched and cached; any provider failure gracefully falls back to the mock
provider so outfit generation never blocks on weather.
"""

from __future__ import annotations

import hashlib
import math
import random
from datetime import date, datetime, timedelta

import httpx
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.core.common import clamp, season_for, utcnow
from app.core.config import get_settings
from app.models import WeatherLog

DEFAULT_LOCATION = ("Ho Chi Minh City", 10.7769, 106.7009)

CONDITIONS = [
    ("clear", "Clear sky"),
    ("partly_cloudy", "Partly cloudy"),
    ("cloudy", "Cloudy"),
    ("showers", "Light showers"),
    ("rain", "Rain"),
    ("thunderstorm", "Thunderstorm"),
    ("fog", "Light fog"),
]


def _rng(*parts: object) -> random.Random:
    seed = hashlib.sha256("|".join(str(p) for p in parts).encode("utf-8")).hexdigest()
    return random.Random(int(seed[:16], 16))


def _condition_weighted(rng: random.Random, temperature: float, precipitation_bias: float) -> tuple[str, str, int]:
    roll = rng.random()
    rain_chance = clamp(0.12 + precipitation_bias, 0.02, 0.85)
    if temperature <= 0 and roll < rain_chance:
        return "snow", "Snow", int(rain_chance * 100)
    if roll < rain_chance * 0.25:
        return "thunderstorm", "Thunderstorm", int(min(0.95, rain_chance * 100 + 20))
    if roll < rain_chance * 0.7:
        return "rain", "Rain", int(rain_chance * 100)
    if roll < rain_chance:
        return "showers", "Light showers", int(rain_chance * 80)
    if roll < rain_chance + 0.12:
        return "fog", "Light fog", 10
    if roll < rain_chance + 0.42:
        return "cloudy", "Cloudy", 20
    if roll < rain_chance + 0.7:
        return "partly_cloudy", "Partly cloudy", 10
    return "clear", "Clear sky", 5


def _summary(temperature: float, condition: str, rain_chance: int) -> str:
    if condition == "snow":
        feel = "Cold and snowy"
    elif condition == "thunderstorm":
        feel = "Stormy"
    elif condition in {"rain", "showers"}:
        feel = "Wet and changeable"
    elif temperature >= 32:
        feel = "Hot and humid"
    elif temperature >= 26:
        feel = "Warm and bright"
    elif temperature >= 18:
        feel = "Mild and comfortable"
    elif temperature >= 10:
        feel = "Cool and crisp"
    else:
        feel = "Cold"

    detail = {
        "clear": "clear skies",
        "partly_cloudy": "some soft clouds",
        "cloudy": "a cloudy sky",
        "showers": "passing showers",
        "rain": "steady rain",
        "thunderstorm": "thunderstorms",
        "snow": "snowfall",
        "fog": "low visibility",
    }.get(condition, "mixed conditions")
    hint = ""
    if rain_chance >= 55:
        hint = " Bring an umbrella or a water-resistant layer."
    elif temperature >= 31:
        hint = " Breathable fabrics will feel best."
    elif temperature <= 8:
        hint = " Plan a warm outer layer."
    return f"{feel} with {detail}, around {round(temperature)}°C.{hint}"


def _base_temperature(lat: float, month: int, day: int) -> float:
    abs_lat = abs(lat)
    # Tropical locations stay warm year-round; higher latitudes have a wider
    # seasonal swing.  Values are illustrative, not a weather forecast.
    equatorial = 27.5 - max(0.0, abs_lat - 15.0) * 0.40
    amplitude = max(1.5, (abs_lat - 10.0) * 0.28)
    phase = (month - 7) / 12 * 2 * math.pi
    if lat < 0:
        phase += math.pi
    seasonal = equatorial + amplitude * math.cos(phase)
    daily = math.sin(day * 1.7 + lat) * 1.6
    return seasonal + daily


def _hourly_temperature(mean: float, hour: float) -> float:
    return mean + 4.5 * math.cos((hour - 15.0) / 24.0 * 2 * math.pi)


def generate_mock_weather(
    location_name: str,
    latitude: float,
    longitude: float,
    now: datetime | None = None,
    planned_time: datetime | None = None,
) -> dict:
    now = now or utcnow()
    start = now.replace(minute=0, second=0, microsecond=0)
    month = start.month
    base = _base_temperature(latitude, month, start.day)
    rng = _rng(location_name.lower(), start.date().isoformat(), round(latitude, 2), round(longitude, 2))
    precipitation_bias = rng.uniform(-0.05, 0.28)

    hourly: list[dict] = []
    for offset in range(0, 25):
        moment = start + timedelta(hours=offset)
        temp = _hourly_temperature(base, moment.hour) + rng.uniform(-0.6, 0.6)
        condition, code, chance = _condition_weighted(rng, temp, precipitation_bias)
        hourly.append(
            {
                "time": moment.isoformat(),
                "temperature_c": round(temp, 1),
                "condition": condition,
                "condition_code": code,
                "precipitation_chance": chance,
                "is_day": 6 <= moment.hour <= 18,
            }
        )

    daily: list[dict] = []
    for offset in range(0, 8):
        day = start.date() + timedelta(days=offset)
        day_rng = _rng(location_name.lower(), day.isoformat(), "daily")
        day_base = _base_temperature(latitude, day.month, day.day) + day_rng.uniform(-1.5, 1.5)
        min_c = day_base - 4.5 + day_rng.uniform(-0.8, 0.8)
        max_c = day_base + 4.0 + day_rng.uniform(-0.8, 0.8)
        condition, code, chance = _condition_weighted(day_rng, day_base, precipitation_bias + day_rng.uniform(-0.1, 0.15))
        daily.append(
            {
                "date": day.isoformat(),
                "min_c": round(min_c, 1),
                "max_c": round(max_c, 1),
                "condition": condition,
                "condition_code": code,
                "precipitation_chance": chance,
            }
        )

    # Current conditions: nearest forecast hour (or planned hour for planning).
    reference = planned_time or now
    reference = reference.replace(tzinfo=None) if reference.tzinfo else reference
    nearest = min(hourly, key=lambda point: abs((datetime.fromisoformat(point["time"]) - reference).total_seconds()))
    temperature = nearest["temperature_c"]
    feels_like = temperature + (0.8 if latitude > 25 else 1.2) - (1.4 if nearest["precipitation_chance"] > 60 else 0)
    humidity = int(clamp(rng.uniform(45, 88), 30, 95))
    wind = round(rng.uniform(4, 22), 1)

    return {
        "location_name": location_name,
        "latitude": latitude,
        "longitude": longitude,
        "temperature_c": round(temperature, 1),
        "feels_like_c": round(feels_like, 1),
        "condition": nearest["condition"],
        "condition_code": nearest["condition_code"],
        "humidity": humidity,
        "wind_kph": wind,
        "precipitation_chance": nearest["precipitation_chance"],
        "is_day": nearest["is_day"],
        "season": season_for(reference.month),
        "summary": _summary(temperature, nearest["condition"], nearest["precipitation_chance"]),
        "source": "mock",
        "fetched_at": now.isoformat(),
        "planned_time": planned_time.isoformat() if planned_time else None,
        "hourly": hourly,
        "daily": daily,
    }


# ---------------------------------------------------------------------------
# Live provider (optional)
# ---------------------------------------------------------------------------
def _fetch_openweather(location_name: str, latitude: float, longitude: float, planned_time: datetime | None) -> dict:
    settings = get_settings()
    if not settings.openweather_api_key:
        raise RuntimeError("OpenWeather API key is not configured")

    params = {
        "lat": latitude,
        "lon": longitude,
        "appid": settings.openweather_api_key,
        "units": "metric",
    }
    with httpx.Client(timeout=8.0) as client:
        current = client.get("https://api.openweathermap.org/data/2.5/weather", params=params)
        current.raise_for_status()
        forecast = client.get("https://api.openweathermap.org/data/2.5/forecast", params=params)
        forecast.raise_for_status()
        forecast_payload = forecast.json()
        current_payload = current.json()

    now = utcnow()
    hourly = []
    for entry in forecast_payload.get("list", [])[:25]:
        moment = datetime.utcfromtimestamp(entry["dt"])
        weather = (entry.get("weather") or [{}])[0]
        condition = _normalise_condition(weather.get("main", "Clear"))
        hourly.append(
            {
                "time": moment.isoformat(),
                "temperature_c": round(entry["main"]["temp"], 1),
                "condition": condition,
                "condition_code": weather.get("main", "Clear").lower().replace(" ", "_"),
                "precipitation_chance": round(entry.get("pop", 0) * 100),
                "is_day": 6 <= moment.hour <= 18,
            }
        )
    if not hourly:
        raise RuntimeError("Weather provider returned no hourly data")

    reference = planned_time or now
    nearest = min(hourly, key=lambda point: abs((datetime.fromisoformat(point["time"]) - reference).total_seconds()))
    temperature = nearest["temperature_c"]
    condition = nearest["condition"]
    chance = nearest["precipitation_chance"]
    weather_main = (current_payload.get("weather") or [{}])[0]

    daily_map: dict[str, dict] = {}
    for entry in forecast_payload.get("list", []):
        moment = datetime.utcfromtimestamp(entry["dt"])
        key = moment.date().isoformat()
        bucket = daily_map.setdefault(
            key,
            {"date": key, "min_c": 99.0, "max_c": -99.0, "condition": condition, "condition_code": "clear", "precipitation_chance": 0},
        )
        bucket["min_c"] = min(bucket["min_c"], round(entry["main"]["temp_min"], 1))
        bucket["max_c"] = max(bucket["max_c"], round(entry["main"]["temp_max"], 1))
        bucket["precipitation_chance"] = max(bucket["precipitation_chance"], round(entry.get("pop", 0) * 100))
    daily = list(daily_map.values())[:7]

    return {
        "location_name": location_name,
        "latitude": latitude,
        "longitude": longitude,
        "temperature_c": round(temperature, 1),
        "feels_like_c": round(current_payload["main"].get("feels_like", temperature), 1),
        "condition": condition,
        "condition_code": weather_main.get("main", "Clear").lower().replace(" ", "_"),
        "humidity": int(current_payload["main"].get("humidity", 60)),
        "wind_kph": round(current_payload.get("wind", {}).get("speed", 0) * 3.6, 1),
        "precipitation_chance": chance,
        "is_day": 6 <= (planned_time or now).hour <= 18,
        "season": season_for(reference.month),
        "summary": _summary(temperature, condition, chance),
        "source": "openweather",
        "fetched_at": now.isoformat(),
        "planned_time": planned_time.isoformat() if planned_time else None,
        "hourly": hourly,
        "daily": daily,
    }


def _normalise_condition(raw: str) -> str:
    key = (raw or "").lower()
    mapping = {
        "clear": "clear",
        "clouds": "cloudy",
        "rain": "rain",
        "drizzle": "showers",
        "thunderstorm": "thunderstorm",
        "snow": "snow",
        "mist": "fog",
        "fog": "fog",
        "haze": "fog",
    }
    return mapping.get(key, "partly_cloudy")


def _planned_key(planned_time: datetime | None) -> str:
    if not planned_time:
        return "now"
    return planned_time.replace(tzinfo=None).strftime("%Y-%m-%dT%H")


def get_weather(
    db: Session,
    *,
    user_id: str | None = None,
    location_name: str | None = None,
    latitude: float | None = None,
    longitude: float | None = None,
    planned_time: datetime | None = None,
    force_refresh: bool = False,
) -> dict:
    settings = get_settings()
    if latitude is None or longitude is None:
        latitude, longitude = DEFAULT_LOCATION[1], DEFAULT_LOCATION[2]
        location_name = location_name or DEFAULT_LOCATION[0]
    location_name = location_name or f"{latitude:.2f}, {longitude:.2f}"

    location_key = f"{location_name.lower()}|{latitude:.2f}|{longitude:.2f}|{_planned_key(planned_time)}"
    now = utcnow()

    if not force_refresh:
        cached = db.scalar(
            select(WeatherLog)
            .where(WeatherLog.location_key == location_key, WeatherLog.expires_at > now)
            .order_by(WeatherLog.fetched_at.desc())
        )
        if cached:
            return cached.payload

    if settings.weather_provider == "openweather" and settings.openweather_api_key:
        try:
            payload = _fetch_openweather(location_name, latitude, longitude, planned_time)
        except Exception:
            payload = generate_mock_weather(location_name, latitude, longitude, planned_time=planned_time)
            payload["source"] = "mock-fallback"
    else:
        payload = generate_mock_weather(location_name, latitude, longitude, planned_time=planned_time)

    log = WeatherLog(
        user_id=user_id,
        location_key=location_key,
        location_name=location_name,
        latitude=latitude,
        longitude=longitude,
        source=payload["source"],
        payload=payload,
        fetched_at=now,
        expires_at=now + timedelta(minutes=settings.weather_cache_minutes),
    )
    db.add(log)
    db.commit()
    return payload
