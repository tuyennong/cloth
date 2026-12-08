"""Image upload and private media access."""

from __future__ import annotations

from pathlib import Path
from typing import Literal

from fastapi import APIRouter, Depends, File, Query, UploadFile, status
from fastapi.responses import FileResponse

from app.api.v1.deps import get_current_user
from app.core.config import get_settings
from app.core.errors import AppError, PermissionDeniedError, ValidationAppError
from app.core.security import verify_media_signature
from app.core.storage import ImageValidationError, get_storage
from app.models import User
from app.schemas.common import ImageUploadOut

router = APIRouter(tags=["media"])

PURPOSE_FOLDER = {"wardrobe": "wardrobe", "person": "person", "avatar": "avatars"}


@router.post("/uploads", response_model=ImageUploadOut, status_code=status.HTTP_201_CREATED)
async def upload_image(
    file: UploadFile = File(...),
    purpose: Literal["wardrobe", "person", "avatar"] = Query(default="wardrobe"),
    user: User = Depends(get_current_user),
):
    settings = get_settings()
    data = await file.read()
    folder = f"{PURPOSE_FOLDER[purpose]}/{user.id}"
    min_dimension = settings.min_person_dimension if purpose == "person" else settings.min_image_dimension
    try:
        stored = get_storage().save_image(
            data,
            folder,
            settings=settings,
            min_dimension=min_dimension,
            max_bytes=settings.max_upload_mb * 1024 * 1024,
        )
    except ImageValidationError as exc:
        raise AppError(
            422,
            "IMAGE_INVALID",
            str(exc),
            {"purpose": purpose, "max_mb": settings.max_upload_mb},
        ) from exc

    return {
        "path": stored.path,
        "image_url": stored.url(settings),
        "width": stored.width,
        "height": stored.height,
        "format": stored.format,
        "size_bytes": stored.size_bytes,
    }


@router.delete("/uploads", response_model=dict)
def delete_upload(
    path: str = Query(min_length=3, max_length=255),
    user: User = Depends(get_current_user),
):
    allowed_prefixes = (f"person/{user.id}/", f"wardrobe/{user.id}/", f"avatars/{user.id}/")
    if not path.startswith(allowed_prefixes):
        raise PermissionDeniedError("You can only delete your own uploaded images.")
    deleted = get_storage().delete(path)
    if not deleted:
        raise ValidationAppError("The image was already removed.")
    return {"message": "Photo deleted."}


@router.get("/media/{path:path}", include_in_schema=False)
def read_media(path: str, exp: int, sig: str):
    """Serve private media only through short-lived signed URLs."""

    settings = get_settings()
    if not verify_media_signature(path, exp, sig, settings):
        raise AppError(status.HTTP_403_FORBIDDEN, "MEDIA_FORBIDDEN", "This media link is invalid or expired.")
    storage = get_storage()
    resolved = storage.resolve(path)
    if not resolved.is_file():
        raise AppError(status.HTTP_404_NOT_FOUND, "MEDIA_NOT_FOUND", "Media not found.")

    suffix = Path(path).suffix.lower()
    media_type = {
        ".jpg": "image/jpeg",
        ".jpeg": "image/jpeg",
        ".png": "image/png",
        ".webp": "image/webp",
        ".gif": "image/gif",
    }.get(suffix, "application/octet-stream")
    return FileResponse(
        resolved,
        media_type=media_type,
        headers={"Cache-Control": "private, max-age=3600", "X-Content-Type-Options": "nosniff"},
    )
