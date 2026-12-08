"""Virtual try-on pipeline: validation, queued background job, result storage."""

from __future__ import annotations

import io
import time
from datetime import datetime, timedelta
from pathlib import Path

from PIL import Image, ImageFilter, ImageOps, ImageStat
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.ai.tryon_provider import GarmentImage, render_tryon
from app.core.common import utcnow
from app.core.config import get_settings
from app.core.errors import NotFoundError, UsageLimitError, ValidationAppError
from app.core.storage import Storage, get_storage
from app.models import Outfit, TryOnResult, TryOnSession, User
from app.repositories import outfit_repository, tryon_repository, wardrobe_repository
from app.schemas.tryon import TryOnCreateRequest
from app.services import serializers

STATUS_LABELS = {
    "queued": "Waiting in the generation queue",
    "validating": "Checking your photo",
    "processing": "Styling your preview",
    "completed": "Preview ready",
    "failed": "Generation failed",
}


def validate_person_image(path: Path, settings=None) -> dict:
    settings = settings or get_settings()
    issues: list[str] = []
    guidance: list[str] = []
    fatal = False
    metrics: dict = {}

    try:
        with Image.open(path) as source:
            image = ImageOps.exif_transpose(source).convert("RGB")
            width, height = image.size
            gray = image.convert("L")
            stats = ImageStat.Stat(gray)
            brightness = float(stats.mean[0])
            contrast = float(stats.stddev[0])
            edges = gray.filter(ImageFilter.FIND_EDGES)
            sharpness = float(ImageStat.Stat(edges).var[0])
            metrics = {
                "width": width,
                "height": height,
                "brightness": round(brightness, 1),
                "contrast": round(contrast, 1),
                "sharpness": round(sharpness, 1),
            }
    except Exception:
        return {
            "passed": False,
            "score": 0.0,
            "issues": ["The photo could not be read."],
            "guidance": ["Try another JPEG, PNG or WebP photo."],
            "metrics": {},
        }

    if min(width, height) < settings.min_person_dimension:
        issues.append(f"Photo is small ({width}×{height}px).")
        guidance.append(f"Use a photo at least {settings.min_person_dimension}px on the short side.")
        fatal = True

    aspect = width / max(1, height)
    if aspect > 2.6 or aspect < 0.36:
        issues.append("The framing is very wide or very tall.")
        guidance.append("Choose a full-body or upper-body photo with space around you.")
        fatal = True

    if brightness < 28:
        issues.append("The photo is too dark.")
        guidance.append("Move to softer, even light and avoid strong backlight.")
        fatal = True
    elif brightness > 245:
        issues.append("The photo looks overexposed.")
        guidance.append("Avoid direct flash or blown-out backgrounds.")
        fatal = True

    if contrast < 7:
        issues.append("The photo looks flat or mostly blank.")
        guidance.append("Use a clearly visible photo of a person.")
        fatal = True

    if sharpness < 5 and not fatal:
        issues.append("The photo looks a little blurry.")
        guidance.append("Hold the camera steady for a sharper result.")

    penalty = min(0.4, len(issues) * 0.12)
    score = max(0.0, round(1.0 - penalty, 2))
    if not issues:
        guidance.append("Photo looks good. Clear, front-facing photos work best.")

    return {
        "passed": not fatal,
        "score": score,
        "issues": issues,
        "guidance": guidance,
        "metrics": metrics,
        "checked_at": utcnow().isoformat(),
    }


def _garments_from_snapshots(snapshots: list[dict], storage: Storage) -> list[GarmentImage]:
    garments: list[GarmentImage] = []
    for snapshot in snapshots:
        path = snapshot.get("image_path")
        resolved = storage.resolve(path) if path else None
        garments.append(
            GarmentImage(
                slot=snapshot.get("slot", "top"),
                label=snapshot.get("name", "Garment"),
                path=resolved,
                color_name=snapshot.get("color_name", "neutral"),
            )
        )
    return garments


def _limit_check(db: Session, user_id: str) -> None:
    settings = get_settings()
    day_start = utcnow().replace(hour=0, minute=0, second=0, microsecond=0)
    used = tryon_repository.count_sessions_since(db, user_id, day_start)
    if used >= settings.tryon_daily_limit:
        raise UsageLimitError(
            f"You have used all {settings.tryon_daily_limit} try-on generations for today.",
            {"limit": settings.tryon_daily_limit, "used": used, "resets_at": (day_start + timedelta(days=1)).isoformat()},
        )


def _owned_outfit(db: Session, user_id: str, outfit_id: str) -> Outfit:
    outfit = outfit_repository.get_outfit(db, user_id, outfit_id)
    if not outfit:
        raise NotFoundError("Outfit not found")
    return outfit


def create_session(db: Session, user: User, request: TryOnCreateRequest) -> TryOnSession:
    settings = get_settings()
    storage = get_storage()
    _limit_check(db, user.id)

    outfit: Outfit | None = None
    garments: list[dict] = []

    if request.outfit_id:
        outfit = _owned_outfit(db, user.id, request.outfit_id)
        for item in sorted(outfit.items, key=lambda entry: entry.position):
            snapshot = dict(item.snapshot)
            snapshot["slot"] = item.slot
            garments.append(snapshot)
    else:
        owned_items = wardrobe_repository.items_by_ids(db, user.id, request.item_ids)
        if len(owned_items) != len(set(request.item_ids)):
            raise ValidationAppError("One or more selected garments are not in your wardrobe.")
        for item in owned_items:
            snapshot = serializers.snapshot_from_clothing(item, settings)
            snapshot["slot"] = {  # map category -> try-on slot
                "tops": "top",
                "bottoms": "bottom",
                "dresses": "dress",
                "outerwear": "outerwear",
                "shoes": "shoes",
                "bags": "bag",
                "accessories": "accessory",
            }.get(item.category_slug, "top")
            garments.append(snapshot)

    garments = [garment for garment in garments if garment.get("slot") in {"top", "bottom", "dress", "outerwear", "shoes", "bag"}]
    if not garments:
        raise ValidationAppError("Choose at least one top, bottom, dress, outerwear, shoes or bag for the try-on.")

    person_path = request.person_image_path
    if not person_path:
        raise ValidationAppError("Upload a personal photo before starting a try-on.")
    expected_prefix = f"person/{user.id}/"
    if not person_path.startswith(expected_prefix):
        raise ValidationAppError("The photo must be uploaded through the app for this profile.")
    resolved = storage.resolve(person_path)
    if not resolved.is_file():
        raise ValidationAppError("The uploaded photo could not be found. Please upload it again.")

    quality = validate_person_image(resolved, settings)
    provider = (request.provider or settings.tryon_provider or "mock").lower()
    allowed_providers = {"mock", "fashn", "replicate"}
    if provider not in allowed_providers:
        raise ValidationAppError(f"Unknown try-on provider '{provider}'.")
    if provider != "mock" and provider != settings.tryon_provider:
        raise ValidationAppError("That provider is not enabled on this server.")

    session = TryOnSession(
        user_id=user.id,
        outfit_id=outfit.id if outfit else None,
        person_image_path=person_path,
        garment_snapshot=garments,
        provider=provider,
        status="queued",
        quality=quality,
    )
    if not quality.get("passed"):
        session.status = "failed"
        session.error_code = "IMAGE_QUALITY"
        session.error_message = "The photo did not pass the quality check. " + " ".join(quality.get("guidance", []))
        session.completed_at = utcnow()
    db.add(session)
    db.commit()
    db.refresh(session)
    return session


def run_session(session_id: str) -> None:
    """Background worker. Uses its own database session and is safe to retry."""

    from app.database.session import get_session_factory

    settings = get_settings()
    storage = get_storage()
    db = get_session_factory()()
    try:
        session = db.get(TryOnSession, session_id)
        if not session or session.status not in {"queued", "processing"}:
            return

        session.status = "processing"
        session.started_at = utcnow()
        db.add(session)
        db.commit()

        if settings.mock_tryon_delay_seconds > 0:
            time.sleep(min(settings.mock_tryon_delay_seconds, 3.0))

        person_path = storage.resolve(session.person_image_path)
        if not person_path.is_file():
            raise ValidationAppError("The source photo is no longer available.")

        garments = _garments_from_snapshots(session.garment_snapshot, storage)
        if not garments:
            raise ValidationAppError("No garments were provided for generation.")

        outcome = render_tryon(person_path, garments, session.provider)

        # Basic output quality check.
        with Image.open(io.BytesIO(outcome.image_bytes)) as produced:
            produced = produced.convert("RGB")
            width, height = produced.size
            output_quality = {
                "width": width,
                "height": height,
                "bytes": len(outcome.image_bytes),
                "checks": {"usable": width >= 256 and height >= 256},
                "render": outcome.quality,
            }
            if width < 128 or height < 128:
                raise ValidationAppError("The generated preview was too small. Try another photo.")

        path = storage.save_bytes(outcome.image_bytes, ".jpg", f"tryon/{session.user_id}")
        result = TryOnResult(
            session_id=session.id,
            image_path=path,
            quality=output_quality,
        )
        db.add(result)
        session.status = "completed"
        session.completed_at = utcnow()
        session.error_code = None
        session.error_message = None
        db.add(session)
        db.commit()
    except Exception as exc:  # noqa: BLE001 - failure must be surfaced to the client
        db.rollback()
        session = db.get(TryOnSession, session_id)
        if session:
            detail = getattr(exc, "detail", None)
            if isinstance(detail, dict):
                code = detail.get("code") or "GENERATION_FAILED"
                message = detail.get("message") or str(detail)
            else:
                code = "GENERATION_FAILED"
                message = str(detail or exc)
            session.status = "failed"
            session.error_code = code
            session.error_message = message
            session.completed_at = utcnow()
            db.add(session)
            db.commit()
    finally:
        db.close()


def get_session_or_404(db: Session, user_id: str, session_id: str) -> TryOnSession:
    session = tryon_repository.get_session(db, user_id, session_id)
    if not session:
        raise NotFoundError("Try-on session not found")
    return session


def delete_result(db: Session, user_id: str, result_id: str) -> None:
    result = tryon_repository.get_result(db, user_id, result_id)
    if not result:
        raise NotFoundError("Try-on result not found")
    get_storage().delete(result.image_path)
    from app.models import Favorite

    favorites = db.scalars(
        select(Favorite).where(Favorite.user_id == user_id, Favorite.tryon_result_id == result_id)
    ).all()
    for favorite in favorites:
        db.delete(favorite)
    db.delete(result)
    db.commit()


def delete_session(db: Session, user_id: str, session_id: str) -> None:
    session = tryon_repository.get_session(db, user_id, session_id)
    if not session:
        raise NotFoundError("Try-on session not found")
    storage = get_storage()
    for result in session.results:
        storage.delete(result.image_path)
    from app.models import Favorite

    for result in session.results:
        for favorite in db.scalars(
            select(Favorite).where(Favorite.user_id == user_id, Favorite.tryon_result_id == result.id)
        ).all():
            db.delete(favorite)
    db.delete(session)
    db.commit()


def serialize_session(session: TryOnSession, db: Session, user_id: str, settings=None) -> dict:
    settings = settings or get_settings()
    outfit = None
    if session.outfit_id:
        outfit_model = outfit_repository.get_outfit(db, user_id, session.outfit_id)
        if outfit_model:
            outfit = serializers.outfit_out(outfit_model, settings)

    results = [
        {
            "id": result.id,
            "image_url": serializers.media_url(result.image_path, settings),
            "is_saved": result.is_saved,
            "created_at": result.created_at,
        }
        for result in session.results
        if result.deleted_at is None
    ]

    garment_items = []
    for snapshot in session.garment_snapshot or []:
        garment_items.append(serializers.snapshot_out(snapshot, settings))

    return {
        "id": session.id,
        "status": session.status,
        "provider": session.provider,
        "person_image_url": serializers.media_url(session.person_image_path, settings),
        "quality": session.quality or {},
        "error_message": session.error_message,
        "garment_items": garment_items,
        "outfit": outfit,
        "results": results,
        "created_at": session.created_at,
        "updated_at": session.updated_at,
        "started_at": session.started_at,
        "completed_at": session.completed_at,
        "disclaimer": (
            "This is a photo-based AI simulation, not a live fitting room. "
            "Garment detail, size and fit are not guaranteed."
        ),
    }
