"""Try-on provider abstraction.

``mock`` composes a clearly-labelled simulation preview on-device-server with
Pillow so the whole prototype runs offline.  ``fashn``/``replicate`` delegate
to a configured external try-on endpoint; the Android client never holds the
provider key.
"""

from __future__ import annotations

import base64
import io
import time
from dataclasses import dataclass, field
from pathlib import Path

import httpx
from PIL import Image, ImageDraw, ImageFilter, ImageFont, ImageOps

from app.core.config import get_settings
from app.core.errors import ProviderError
from app.core.imaging import load_font


@dataclass
class GarmentImage:
    slot: str
    label: str
    path: Path | None = None
    color_name: str = "neutral"


@dataclass
class TryOnOutcome:
    image_bytes: bytes
    quality: dict = field(default_factory=dict)
    provider: str = "mock"


_PLACEMENT = {
    # slot: (center_x_ratio, center_y_ratio, width_ratio)
    "dress": (0.5, 0.52, 0.50),
    "top": (0.5, 0.35, 0.46),
    "outerwear": (0.5, 0.38, 0.62),
    "bottom": (0.5, 0.68, 0.42),
    "shoes": (0.5, 0.90, 0.32),
    "bag": (0.79, 0.62, 0.18),
    "accessory": (0.5, 0.30, 0.14),
}


def _trim_transparent(image: Image.Image) -> Image.Image:
    if image.mode != "RGBA":
        image = image.convert("RGBA")
    bbox = image.getbbox()
    return image.crop(bbox) if bbox else image


def _paste_garment(canvas: Image.Image, garment_path: Path, slot: str) -> None:
    try:
        garment = _trim_transparent(Image.open(garment_path))
    except Exception:
        return

    width, height = canvas.size
    center_x, center_y, width_ratio = _PLACEMENT.get(slot, (0.5, 0.5, 0.4))
    target_w = int(width * width_ratio)
    ratio = target_w / max(1, garment.width)
    target_h = max(1, int(garment.height * ratio))
    if target_h > height * 0.65:
        ratio = (height * 0.65) / max(1, garment.height)
        target_w = max(1, int(garment.width * ratio))
        target_h = max(1, int(garment.height * ratio))
    garment = garment.resize((target_w, target_h), Image.LANCZOS)

    # Soft contact shadow so the overlay looks intentional rather than pasted.
    shadow = Image.new("RGBA", (target_w + 24, target_h + 24), (0, 0, 0, 0))
    shadow_shape = Image.new("RGBA", (target_w, target_h), (30, 24, 40, 70))
    shadow.paste(shadow_shape, (12, 14), shadow_shape)
    shadow = shadow.filter(ImageFilter.GaussianBlur(9))

    x = int(width * center_x - target_w / 2)
    y = int(height * center_y - target_h / 2)
    x = max(0, min(width - target_w, x))
    y = max(0, min(height - target_h, y))

    canvas.alpha_composite(shadow, (max(0, x - 12), max(0, y - 12)))
    garment = garment.copy()
    alpha = garment.getchannel("A").point(lambda value: int(value * 0.82))
    garment.putalpha(alpha)
    canvas.alpha_composite(garment, (x, y))


def compose_mock_tryon(person_path: Path, garments: list[GarmentImage]) -> TryOnOutcome:
    """Create a pastel, watermarked simulation preview.

    This is intentionally a simulation: garments are overlaid onto the photo to
    communicate the styling idea, not to predict real fit.
    """

    with Image.open(person_path) as source:
        person = ImageOps.exif_transpose(source).convert("RGBA")

    max_side = 1280
    if max(person.size) > max_side:
        scale = max_side / max(person.size)
        person = person.resize((int(person.width * scale), int(person.height * scale)), Image.LANCZOS)

    canvas = person.copy()
    for garment in garments:
        if garment.path and garment.path.is_file():
            _paste_garment(canvas, garment.path, garment.slot)

    # Pastel scrim + honest watermark.
    width, height = canvas.size
    draw = ImageDraw.Draw(canvas, "RGBA")
    band_height = max(44, int(height * 0.056))
    band_y = int(height * 0.022)
    margin = int(width * 0.07)
    draw.rounded_rectangle(
        (margin, band_y, width - margin, band_y + band_height),
        radius=int(band_height / 2),
        fill=(255, 247, 242, 225),
        outline=(57, 53, 66, 36),
        width=2,
    )
    font = load_font(max(12, int(band_height * 0.30)))
    text = "AI TRY-ON SIMULATION  •  preview only, not a real fit"
    bbox = draw.textbbox((0, 0), text, font=font)
    text_w = bbox[2] - bbox[0]
    text_h = bbox[3] - bbox[1]
    draw.text(
        ((width - text_w) / 2, band_y + (band_height - text_h) / 2 - bbox[1]),
        text,
        font=font,
        fill=(57, 53, 66, 235),
    )

    # Small brand dot for a premium feel.
    dot_r = max(5, int(width * 0.012))
    draw.ellipse(
        (margin, height - margin - dot_r * 2, margin + dot_r * 2, height - margin),
        fill=(255, 221, 229, 210),
    )

    output = io.BytesIO()
    canvas.convert("RGB").save(output, format="JPEG", quality=90, optimize=True)
    return TryOnOutcome(
        image_bytes=output.getvalue(),
        quality={"render": "simulation", "garments_applied": len(garments)},
        provider="mock",
    )


def _remote_tryon(person_path: Path, garments: list[GarmentImage]) -> TryOnOutcome:
    settings = get_settings()
    if not settings.tryon_api_url or not settings.tryon_api_key:
        raise ProviderError(
            "The configured try-on provider is missing TRYON_API_URL or TRYON_API_KEY",
            {"provider": settings.tryon_provider},
        )

    payload = {
        "person_image_base64": base64.b64encode(person_path.read_bytes()).decode("ascii"),
        "garments": [
            {
                "slot": garment.slot,
                "label": garment.label,
                "image_base64": base64.b64encode(garment.path.read_bytes()).decode("ascii"),
            }
            for garment in garments
            if garment.path and garment.path.is_file()
        ],
    }
    started = time.monotonic()
    try:
        with httpx.Client(timeout=90.0) as client:
            response = client.post(
                settings.tryon_api_url,
                headers={"Authorization": f"Bearer {settings.tryon_api_key}"},
                json=payload,
            )
            response.raise_for_status()
            body = response.json()
            if body.get("image_base64"):
                image_bytes = base64.b64decode(body["image_base64"])
            elif body.get("image_url"):
                download = client.get(body["image_url"], timeout=60.0)
                download.raise_for_status()
                image_bytes = download.content
            else:
                raise ProviderError("Try-on provider returned no image", {"provider": settings.tryon_provider})
    except ProviderError:
        raise
    except Exception as exc:
        raise ProviderError("Try-on provider request failed", {"provider": settings.tryon_provider}) from exc

    elapsed = round(time.monotonic() - started, 2)
    return TryOnOutcome(
        image_bytes=image_bytes,
        quality={"render": settings.tryon_provider, "provider_seconds": elapsed},
        provider=settings.tryon_provider,
    )


def render_tryon(person_path: Path, garments: list[GarmentImage], provider: str | None = None) -> TryOnOutcome:
    provider = (provider or get_settings().tryon_provider or "mock").lower()
    if provider == "mock":
        return compose_mock_tryon(person_path, garments)
    return _remote_tryon(person_path, garments)
