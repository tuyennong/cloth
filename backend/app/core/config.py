"""Application configuration.

Secrets and environment-specific values are read from environment variables
(or a local .env file loaded by the run script).  Nothing secret is ever
shipped inside the Android application.
"""

from __future__ import annotations

import os
from dataclasses import dataclass, field
from functools import lru_cache
from pathlib import Path

BACKEND_DIR = Path(__file__).resolve().parents[2]


def _bool(value: str | None, default: bool = False) -> bool:
    if value is None:
        return default
    return value.strip().lower() in {"1", "true", "yes", "on"}


def _int(value: str | None, default: int) -> int:
    try:
        return int(value) if value is not None else default
    except ValueError:
        return default


def _float(value: str | None, default: float) -> float:
    try:
        return float(value) if value is not None else default
    except ValueError:
        return default


@dataclass(frozen=True)
class Settings:
    project_name: str = "AI Fashion Stylist API"
    version: str = "0.1.0"
    api_v1_prefix: str = "/api/v1"
    environment: str = "development"
    debug: bool = True

    # --- persistence -----------------------------------------------------
    database_url: str = ""
    storage_dir: Path = field(default_factory=lambda: BACKEND_DIR / "data" / "storage")
    data_dir: Path = field(default_factory=lambda: BACKEND_DIR / "data")

    # --- security --------------------------------------------------------
    guest_token_secret: str = "dev-guest-secret-change-me"
    media_signing_secret: str = "dev-media-secret-change-me"
    media_url_ttl_seconds: int = 60 * 60 * 24
    cors_origins: list[str] = field(default_factory=lambda: ["*"])

    # --- uploads ---------------------------------------------------------
    max_upload_mb: int = 10
    min_image_dimension: int = 128
    min_person_dimension: int = 256

    # --- weather ---------------------------------------------------------
    weather_provider: str = "mock"  # mock | openweather
    openweather_api_key: str = ""
    weather_cache_minutes: int = 30

    # --- ai --------------------------------------------------------------
    tryon_provider: str = "mock"  # mock | fashn | replicate
    tryon_api_key: str = ""
    tryon_api_url: str = ""
    tryon_daily_limit: int = 20
    mock_tryon_delay_seconds: float = 0.8
    llm_provider: str = "template"  # template | openai
    openai_api_key: str = ""
    openai_model: str = "gpt-4o-mini"
    llm_timeout_seconds: float = 12.0

    # --- demo ------------------------------------------------------------
    demo_mode: bool = True


@lru_cache(maxsize=1)
def get_settings() -> Settings:
    """Build settings from the process environment (cached)."""

    database_url = os.getenv("DATABASE_URL", "").strip()
    if not database_url:
        database_url = f"sqlite:///{(BACKEND_DIR / 'data' / 'app.db').as_posix()}"

    origins = os.getenv("CORS_ORIGINS", "*")
    cors_origins = [o.strip() for o in origins.split(",") if o.strip()] or ["*"]

    weather_provider = os.getenv("WEATHER_PROVIDER", "").strip().lower()
    if not weather_provider:
        weather_provider = "openweather" if os.getenv("OPENWEATHER_API_KEY") else "mock"

    return Settings(
        project_name=os.getenv("PROJECT_NAME", "AI Fashion Stylist API"),
        environment=os.getenv("ENVIRONMENT", "development"),
        debug=_bool(os.getenv("DEBUG"), True),
        database_url=database_url,
        storage_dir=Path(os.getenv("STORAGE_DIR", str(BACKEND_DIR / "data" / "storage"))),
        data_dir=Path(os.getenv("DATA_DIR", str(BACKEND_DIR / "data"))),
        guest_token_secret=os.getenv("GUEST_TOKEN_SECRET", "dev-guest-secret-change-me"),
        media_signing_secret=os.getenv("MEDIA_SIGNING_SECRET", "dev-media-secret-change-me"),
        media_url_ttl_seconds=_int(os.getenv("MEDIA_URL_TTL_SECONDS"), 60 * 60 * 24),
        cors_origins=cors_origins,
        max_upload_mb=_int(os.getenv("MAX_UPLOAD_MB"), 10),
        weather_provider=weather_provider,
        openweather_api_key=os.getenv("OPENWEATHER_API_KEY", ""),
        weather_cache_minutes=_int(os.getenv("WEATHER_CACHE_MINUTES"), 30),
        tryon_provider=os.getenv("TRYON_PROVIDER", "mock").strip().lower(),
        tryon_api_key=os.getenv("TRYON_API_KEY", ""),
        tryon_api_url=os.getenv("TRYON_API_URL", ""),
        tryon_daily_limit=_int(os.getenv("TRYON_DAILY_LIMIT"), 20),
        mock_tryon_delay_seconds=_float(os.getenv("MOCK_TRYON_DELAY_SECONDS"), 0.8),
        llm_provider=os.getenv("LLM_PROVIDER", "template").strip().lower(),
        openai_api_key=os.getenv("OPENAI_API_KEY", ""),
        openai_model=os.getenv("OPENAI_MODEL", "gpt-4o-mini"),
        llm_timeout_seconds=_float(os.getenv("LLM_TIMEOUT_SECONDS"), 12.0),
        demo_mode=_bool(os.getenv("DEMO_MODE"), True),
    )


def reset_settings_cache() -> None:
    """Used by tests after environment changes."""

    get_settings.cache_clear()
