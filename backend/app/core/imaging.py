"""Small Pillow helpers shared by preview and try-on rendering."""

from __future__ import annotations

from PIL import Image, ImageFont

_FONT_CANDIDATES = [
    "C:/Windows/Fonts/segoeuisb.ttf",
    "C:/Windows/Fonts/segoeui.ttf",
    "C:/Windows/Fonts/arialbd.ttf",
    "C:/Windows/Fonts/arial.ttf",
    "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
    "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
    "/System/Library/Fonts/Supplemental/Arial.ttf",
]


def load_font(size: int, bold: bool = False) -> ImageFont.ImageFont:
    candidates = _FONT_CANDIDATES if not bold else _FONT_CANDIDATES[0::2] + _FONT_CANDIDATES[1::2]
    for candidate in candidates:
        try:
            return ImageFont.truetype(candidate, size)
        except Exception:
            continue
    return ImageFont.load_default()


def fit_contain(image: Image.Image, max_width: int, max_height: int) -> Image.Image:
    ratio = min(max_width / max(1, image.width), max_height / max(1, image.height))
    return image.resize((max(1, int(image.width * ratio)), max(1, int(image.height * ratio))), Image.LANCZOS)
