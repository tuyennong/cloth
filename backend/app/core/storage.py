"""Private local object storage for uploaded and generated images.

Files live outside any public directory and are only reachable through the
signed ``/api/v1/media/{path}`` endpoint.  The interface is intentionally
small so a cloud object store (S3, GCS, Azure Blob) can be swapped in later
without touching feature code.
"""

from __future__ import annotations

import io
import uuid
from dataclasses import dataclass
from pathlib import Path

from fastapi import HTTPException, status
from PIL import Image, ImageOps, UnidentifiedImageError

from app.core.config import Settings, get_settings
from app.core.security import build_media_url

ALLOWED_FORMATS = {"JPEG", "PNG", "WEBP"}
FORMAT_SUFFIX = {"JPEG": ".jpg", "PNG": ".png", "WEBP": ".webp"}


class ImageValidationError(ValueError):
    """Raised when an upload is not a usable image."""


@dataclass(frozen=True)
class StoredImage:
    path: str
    width: int
    height: int
    format: str
    size_bytes: int

    def url(self, settings: Settings | None = None) -> str | None:
        return build_media_url(self.path, settings or get_settings())


class Storage:
    def __init__(self, root: Path | None = None) -> None:
        settings = get_settings()
        self.root = Path(root or settings.storage_dir).resolve()
        self.root.mkdir(parents=True, exist_ok=True)

    # ------------------------------------------------------------------
    # paths
    # ------------------------------------------------------------------
    def resolve(self, relative_path: str) -> Path:
        candidate = (self.root / relative_path).resolve()
        if not str(candidate).startswith(str(self.root)):
            raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Invalid media path")
        return candidate

    def exists(self, relative_path: str | None) -> bool:
        if not relative_path:
            return False
        try:
            return self.resolve(relative_path).is_file()
        except HTTPException:
            return False

    # ------------------------------------------------------------------
    # writes
    # ------------------------------------------------------------------
    def save_bytes(self, data: bytes, suffix: str, folder: str, filename: str | None = None) -> str:
        directory = self.resolve(folder)
        directory.mkdir(parents=True, exist_ok=True)
        name = filename or f"{uuid.uuid4().hex}{suffix}"
        target = directory / name
        target.write_bytes(data)
        return target.relative_to(self.root).as_posix()

    def save_image(
        self,
        data: bytes,
        folder: str,
        settings: Settings | None = None,
        min_dimension: int | None = None,
        max_bytes: int | None = None,
    ) -> StoredImage:
        settings = settings or get_settings()
        max_bytes = max_bytes or settings.max_upload_mb * 1024 * 1024
        if len(data) > max_bytes:
            raise ImageValidationError(f"Image is larger than {settings.max_upload_mb} MB")
        if not data:
            raise ImageValidationError("Empty image upload")

        try:
            with Image.open(io.BytesIO(data)) as probe:
                probe.verify()
            with Image.open(io.BytesIO(data)) as image:
                source_format = (image.format or "").upper()
                if source_format not in ALLOWED_FORMATS:
                    raise ImageValidationError("Use a JPEG, PNG or WebP image")
                image = ImageOps.exif_transpose(image)
                width, height = image.size
                required = min_dimension or settings.min_image_dimension
                if min(width, height) < required:
                    raise ImageValidationError(
                        f"Image is too small. Minimum {required}×{required}px (got {width}×{height}px)"
                    )
                if width * height > 40_000_000:
                    raise ImageValidationError("Image dimensions are too large")

                # Normalise: drop metadata (privacy) and keep transparency when present.
                has_alpha = image.mode in {"RGBA", "LA"} or "transparency" in image.info
                if has_alpha:
                    image = image.convert("RGBA")
                    suffix = ".png"
                    saved_format = "PNG"
                    out = io.BytesIO()
                    image.save(out, format="PNG", optimize=True)
                else:
                    image = image.convert("RGB")
                    suffix = ".jpg"
                    saved_format = "JPEG"
                    out = io.BytesIO()
                    image.save(out, format="JPEG", quality=88, optimize=True)
                clean_bytes = out.getvalue()

            relative = self.save_bytes(clean_bytes, suffix, folder)
            return StoredImage(
                path=relative,
                width=width,
                height=height,
                format=saved_format,
                size_bytes=len(clean_bytes),
            )
        except UnidentifiedImageError as exc:
            raise ImageValidationError("The file is not a readable image") from exc
        except ImageValidationError:
            raise
        except Exception as exc:  # pragma: no cover - defensive
            raise ImageValidationError("The image could not be processed") from exc

    # ------------------------------------------------------------------
    # deletes
    # ------------------------------------------------------------------
    def delete(self, relative_path: str | None) -> bool:
        if not relative_path:
            return False
        try:
            target = self.resolve(relative_path)
        except HTTPException:
            return False
        if target.is_file():
            target.unlink(missing_ok=True)
            return True
        return False

    def delete_prefix(self, prefix: str) -> None:
        import shutil

        try:
            target = self.resolve(prefix)
        except HTTPException:
            return
        if target.is_dir():
            shutil.rmtree(target, ignore_errors=True)


_storage: Storage | None = None


def get_storage() -> Storage:
    global _storage
    if _storage is None:
        _storage = Storage()
    return _storage


def reset_storage() -> None:
    global _storage
    _storage = None
