"""Compose a pastel collage preview for a generated outfit."""

from __future__ import annotations

import io
from pathlib import Path

from PIL import Image, ImageDraw

from app.core.config import Settings, get_settings
from app.core.imaging import fit_contain, load_font
from app.core.storage import get_storage

CREAM = (255, 247, 242)
CARD = (255, 253, 252)
INK = (57, 53, 66)
MUTED = (128, 121, 133)
PINK = (255, 221, 229)
LAVENDER = (232, 223, 255)

CANVAS_W, CANVAS_H = 900, 1040


def compose_outfit_preview(
    user_id: str,
    title: str,
    subtitle: str,
    items: list[dict],
    settings: Settings | None = None,
) -> str | None:
    """Render items into a collage and store it privately.  Returns relative path."""

    settings = settings or get_settings()
    if not items:
        return None

    canvas = Image.new("RGB", (CANVAS_W, CANVAS_H), CREAM)
    draw = ImageDraw.Draw(canvas)

    # Decorative pastel blobs.
    draw.ellipse((-90, -80, 260, 230), fill=PINK)
    draw.ellipse((CANVAS_W - 230, 40, CANVAS_W + 80, 330), fill=LAVENDER)

    title_font = load_font(46, bold=True)
    subtitle_font = load_font(24)
    label_font = load_font(22, bold=True)
    tag_font = load_font(19)

    draw.text((56, 54), "AI Fashion Stylist", font=subtitle_font, fill=MUTED)
    draw.text((56, 88), title[:34], font=title_font, fill=INK)
    draw.text((56, 150), subtitle[:58], font=subtitle_font, fill=MUTED)

    columns = 2 if len(items) > 1 else 1
    visible_items = items[:6]
    rows = max(1, (len(visible_items) + columns - 1) // columns)
    top = 205
    gap = 26
    side = 48
    grid_w = CANVAS_W - side * 2
    card_w = (grid_w - gap * (columns - 1)) // columns
    available_h = CANVAS_H - top - 54 - gap * (rows - 1)
    card_h = min(360, max(200, available_h // rows))
    storage = get_storage()

    for index, entry in enumerate(visible_items):
        item = entry.get("item", entry)
        col = index % columns
        row = index // columns
        row_start = row * columns
        in_row = min(columns, len(visible_items) - row_start)
        row_width = in_row * card_w + (in_row - 1) * gap
        row_offset = (grid_w - row_width) // 2
        x = side + row_offset + col * (card_w + gap)
        y = top + row * (card_h + gap)

        draw.rounded_rectangle((x, y, x + card_w, y + card_h), radius=30, fill=CARD)
        draw.rounded_rectangle(
            (x + 18, y + 18, x + card_w - 18, y + card_h - 74),
            radius=24,
            fill=tuple(_hex_to_rgb(item.get("color_hex", "#FFF7F2"), lighten=True)),
        )

        image_path = item.get("image_path")
        image_box = (x + 34, y + 30, x + card_w - 34, y + card_h - 96)
        if image_path:
            file_path: Path = storage.resolve(image_path)
            if file_path.is_file():
                with Image.open(file_path) as garment:
                    garment = garment.convert("RGBA")
                    fitted = fit_contain(
                        garment,
                        image_box[2] - image_box[0],
                        image_box[3] - image_box[1],
                    )
                    canvas.paste(
                        fitted,
                        (
                            image_box[0] + (image_box[2] - image_box[0] - fitted.width) // 2,
                            image_box[1] + (image_box[3] - image_box[1] - fitted.height) // 2,
                        ),
                        fitted,
                    )

        label = str(item.get("name", "Item"))[:20]
        draw.text((x + 28, y + card_h - 64), label, font=label_font, fill=INK)
        slot_tags = str(item.get("category_name") or item.get("category_slug") or "")
        draw.text((x + 28, y + card_h - 36), slot_tags[:26], font=tag_font, fill=MUTED)

    footer_font = load_font(20)
    draw.text(
        (56, CANVAS_H - 38),
        "Styling simulation • images are illustrative",
        font=footer_font,
        fill=MUTED,
    )

    output = io.BytesIO()
    canvas.save(output, format="JPEG", quality=90, optimize=True)
    return storage.save_bytes(output.getvalue(), ".jpg", f"outfits/{user_id}")


def _hex_to_rgb(value: str, lighten: bool = False) -> tuple[int, int, int]:
    value = (value or "#FFF7F2").lstrip("#")
    if len(value) == 3:
        value = "".join(ch * 2 for ch in value)
    try:
        rgb = tuple(int(value[i : i + 2], 16) for i in (0, 2, 4))
    except ValueError:
        rgb = (255, 247, 242)
    if lighten:
        rgb = tuple(min(255, int(channel * 0.35 + 255 * 0.65)) for channel in rgb)
    return rgb  # type: ignore[return-value]
