"""FastAPI application entry point."""

from __future__ import annotations

import logging
from contextlib import asynccontextmanager
from datetime import datetime

from fastapi import FastAPI, Request, status
from fastapi.exceptions import RequestValidationError
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from starlette.exceptions import HTTPException as StarletteHTTPException

from app.api.v1.router import api_router
from app.core.common import utcnow
from app.core.config import get_settings
from app.core.vocabulary import DISCLAIMER
from app.database.base import Base
from app.database.seed import seed_reference_data
from app.database.session import get_engine, get_session_factory

logger = logging.getLogger("ai_fashion_stylist")


@asynccontextmanager
async def lifespan(app: FastAPI):
    settings = get_settings()
    settings.data_dir.mkdir(parents=True, exist_ok=True)
    settings.storage_dir.mkdir(parents=True, exist_ok=True)
    Base.metadata.create_all(bind=get_engine())
    db = get_session_factory()()
    try:
        result = seed_reference_data(db)
        logger.info("Reference data ready: %s", result)
    finally:
        db.close()
    yield


def create_app() -> FastAPI:
    settings = get_settings()
    app = FastAPI(
        title=settings.project_name,
        version=settings.version,
        description=(
            "Backend for the AI Fashion Stylist Android app. Guest-mode prototype with "
            "weather-aware outfit recommendations, a mock catalog and photo-based try-on. "
            "All AI provider keys stay server-side."
        ),
        lifespan=lifespan,
    )

    app.add_middleware(
        CORSMiddleware,
        allow_origins=settings.cors_origins,
        allow_credentials=False,
        allow_methods=["*"],
        allow_headers=["*"],
    )

    @app.exception_handler(StarletteHTTPException)
    async def http_exception_handler(request: Request, exc: StarletteHTTPException):
        detail = exc.detail
        if isinstance(detail, dict) and "code" in detail:
            error = detail
        else:
            error = {"code": "HTTP_ERROR", "message": str(detail), "details": {}}
        return JSONResponse(status_code=exc.status_code, content={"error": error}, headers=exc.headers)

    @app.exception_handler(RequestValidationError)
    async def validation_exception_handler(request: Request, exc: RequestValidationError):
        errors = []
        for entry in exc.errors():
            location = ".".join(str(part) for part in entry.get("loc", []) if part not in {"body", "query"})
            errors.append({"field": location, "message": entry.get("msg", "Invalid value")})
        return JSONResponse(
            status_code=422,
            content={
                "error": {
                    "code": "VALIDATION_ERROR",
                    "message": "Some fields need attention.",
                    "details": {"errors": errors},
                }
            },
        )

    app.include_router(api_router, prefix=settings.api_v1_prefix)

    @app.get("/", include_in_schema=False)
    def root():
        return {
            "name": settings.project_name,
            "version": settings.version,
            "docs": "/docs",
            "api": settings.api_v1_prefix,
            "disclaimer": DISCLAIMER,
        }

    @app.get("/health", tags=["health"])
    def health():
        return {
            "status": "ok",
            "version": settings.version,
            "environment": settings.environment,
            "time": utcnow(),
            "demo_mode": settings.demo_mode,
            "weather_provider": settings.weather_provider,
            "tryon_provider": settings.tryon_provider,
        }

    return app


app = create_app()
