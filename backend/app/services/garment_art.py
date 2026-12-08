"""Procedural pastel garment illustrations for the demo catalog and wardrobe.

Everything is generated locally so the prototype has no external asset
dependencies.  Images are transparent PNGs and are safe to cache publicly.
"""

from __future__ import annotations

import io
import random
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

from app.core.imaging import load_font
from app.core.storage import get_storage

CANVAS = 640


def _rgb(hex_value: str) -> tuple[int, int, int]:
    value = (hex_value or "#FFDDE5").lstrip("#")
    if len(value) == 3:
        value = "".join(ch * 2 for ch in value)
    try:
        return tuple(int(value[i : i + 2], 16) for i in (0, 2, 4))  # type: ignore[return-value]
    except ValueError:
        return (255, 221, 229)


def _shade(color: tuple[int, int, int], factor: float) -> tuple[int, int, int, int]:
    if factor >= 1:
        return tuple(min(255, int(channel + (255 - channel) * (factor - 1))) for channel in color) + (255,)  # type: ignore[return-value]
    return tuple(max(0, int(channel * factor)) for channel in color) + (255,)  # type: ignore[return-value]


def draw_garment(category_slug: str, color_hex: str, seed: str = "", size: int = CANVAS) -> bytes:
    base = _rgb(color_hex)
    rng = random.Random(seed or category_slug)
    scale = size / CANVAS
    canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    shadow = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(canvas)
    shadow_draw = ImageDraw.Draw(shadow)

    def s(value: float) -> int:
        return int(value * scale)

    outline = _shade(base, 0.58)
    dark = _shade(base, 0.44)
    light = _shade(base, 1.18)
    thread = _shade(base, 0.72)

    if category_slug == "tops":
        body = [
            (s(236), s(160)), (s(280), s(126)), (s(360), s(126)), (s(404), s(160)),
            (s(474), s(228)), (s(414), s(276)), (s(388), s(206)), (s(392), s(486)),
            (s(248), s(486)), (s(252), s(206)), (s(226), s(276)), (s(166), s(228)),
        ]
        shadow_draw.polygon([(x, y + s(10)) for x, y in body], fill=(120, 96, 110, 60))
        draw.polygon(body, fill=base + (255,), outline=outline, width=s(7))
        draw.ellipse((s(276), s(118), s(364), s(196)), fill=light, outline=outline, width=s(6))
        draw.line((s(252), s(300), s(388), s(300)), fill=thread, width=s(4))
        draw.line((s(270), s(460), s(330), s(480)), fill=thread, width=s(3))

    elif category_slug == "bottoms":
        shadow_draw.rounded_rectangle((s(228), s(150), s(412), s(540)), radius=s(26), fill=(120, 96, 110, 55))
        draw.rounded_rectangle((s(232), s(138), s(408), s(206)), radius=s(20), fill=base + (255,), outline=outline, width=s(7))
        left = [(s(242), s(190)), (s(316), s(190)), (s(314), s(530)), (s(240), s(530))]
        right = [(s(324), s(190)), (s(398), s(190)), (s(400), s(530)), (s(326), s(530))]
        draw.polygon(left, fill=base + (255,), outline=outline, width=s(7))
        draw.polygon(right, fill=light, outline=outline, width=s(7))
        draw.line((s(320), s(212), s(320), s(300)), fill=outline, width=s(5))
        draw.rounded_rectangle((s(268), s(170), s(300), s(196)), radius=s(5), outline=thread, width=s(3))
        draw.line((s(258), s(250), s(300), s(250)), fill=thread, width=s(3))
        draw.line((s(340), s(250), s(382), s(250)), fill=thread, width=s(3))

    elif category_slug == "dresses":
        shadow_draw.polygon(
            [(s(250), s(200)), (s(390), s(200)), (s(478), s(552)), (s(162), s(552))],
            fill=(120, 96, 110, 55),
        )
        bodice = [(s(272), s(138)), (s(368), s(138)), (s(398), s(214)), (s(242), s(214))]
        draw.polygon(bodice, fill=base + (255,), outline=outline, width=s(7))
        draw.ellipse((s(296), s(122), s(344), s(170)), fill=light, outline=outline, width=s(5))
        skirt = [(s(244), s(206)), (s(396), s(206)), (s(478), s(552)), (s(162), s(552))]
        draw.polygon(skirt, fill=light, outline=outline, width=s(7))
        draw.line((s(320), s(214), s(320), s(540)), fill=thread, width=s(3))
        for offset in (-110, -40, 40, 110):
            draw.line((s(320 + offset * 0.35), s(250), s(320 + offset), s(540)), fill=thread, width=s(3))
        draw.rounded_rectangle((s(248), s(202), s(392), s(226)), radius=s(10), fill=outline)

    elif category_slug == "outerwear":
        shadow_draw.rounded_rectangle((s(214), s(160), s(426), s(534)), radius=s(34), fill=(120, 96, 110, 55))
        draw.rounded_rectangle((s(236), s(150), s(404), s(530)), radius=s(26), fill=base + (255,), outline=outline, width=s(7))
        draw.rounded_rectangle((s(178), s(196), s(252), s(458)), radius=s(26), fill=light, outline=outline, width=s(7))
        draw.rounded_rectangle((s(388), s(196), s(462), s(458)), radius=s(26), fill=light, outline=outline, width=s(7))
        lapel_left = [(s(268), s(150)), (s(320), s(240)), (s(286), s(330)), (s(248), s(196))]
        lapel_right = [(s(372), s(150)), (s(320), s(240)), (s(354), s(330)), (s(392), s(196))]
        draw.polygon(lapel_left, fill=light, outline=outline, width=s(4))
        draw.polygon(lapel_right, fill=light, outline=outline, width=s(4))
        draw.line((s(320), s(330), s(320), s(512)), fill=thread, width=s(4))
        for y in (300, 360, 420):
            draw.ellipse((s(308), s(y), s(326), s(y + 18)), fill=outline)
        draw.rounded_rectangle((s(270), s(466), s(312), s(492)), radius=s(6), outline=thread, width=s(3))

    elif category_slug == "shoes":
        shadow_draw.rounded_rectangle((s(126), s(420), s(516), s(486)), radius=s(30), fill=(120, 96, 110, 55))
        draw.rounded_rectangle((s(132), s(348), s(470), s(448), ), radius=s(42), fill=base + (255,), outline=outline, width=s(7))
        draw.ellipse((s(386), s(320), s(522), s(446)), fill=light, outline=outline, width=s(7))
        draw.rounded_rectangle((s(128), s(432), s(512), s(480)), radius=s(24), fill=light, outline=outline, width=s(6))
        draw.arc((s(150), s(300), s(330), s(400)), start=200, end=340, fill=outline, width=s(6))
        for offset in range(0, 4):
            draw.line((s(226 + offset * 34), s(356), s(258 + offset * 34), s(402)), fill=thread, width=s(4))
        draw.ellipse((s(448), s(360), s(480), s(386)), fill=light, outline=outline, width=s(3))

    elif category_slug == "bags":
        shadow_draw.rounded_rectangle((s(184), s(260), s(456), s(510)), radius=s(36), fill=(120, 96, 110, 55))
        draw.arc((s(248), s(148), s(392), s(336)), start=180, end=360, fill=outline, width=s(16))
        draw.rounded_rectangle((s(186), s(254), s(454), s(506)), radius=s(34), fill=base + (255,), outline=outline, width=s(7))
        draw.rounded_rectangle((s(186), s(254), s(454), s(344)), radius=s(28), fill=light, outline=outline, width=s(6))
        draw.ellipse((s(300), s(316), s(340), s(360)), fill=outline)
        draw.ellipse((s(306), s(322), s(334), s(354)), fill=light)
        draw.line((s(218), s(404), s(422), s(404)), fill=thread, width=s(3))

    else:  # accessories
        shadow_draw.rounded_rectangle((s(128), s(282), s(512), s(392)), radius=s(40), fill=(120, 96, 110, 45))
        draw.rounded_rectangle((s(132), s(276), s(304), s(388)), radius=s(34), fill=base + (255,), outline=outline, width=s(8))
        draw.rounded_rectangle((s(336), s(276), s(508), s(388)), radius=s(34), fill=base + (255,), outline=outline, width=s(8))
        draw.rounded_rectangle((s(132), s(276), s(304), s(324)), radius=s(24), fill=light, outline=outline, width=s(5))
        draw.rounded_rectangle((s(336), s(276), s(508), s(324)), radius=s(24), fill=light, outline=outline, width=s(5))
        draw.line((s(304), s(306), s(336), s(306)), fill=outline, width=s(10))

    # Soft hand-drawn sparkle details.
    for _ in range(4):
        x = s(rng.uniform(90, 550))
        y = s(rng.uniform(90, 550))
        radius = s(rng.uniform(2, 5))
        draw.ellipse((x - radius, y - radius, x + radius, y + radius), fill=(255, 255, 255, 150))

    shadow = shadow.filter(ImageFilter.GaussianBlur(s(8)))
    composed = Image.alpha_composite(shadow, canvas)

    # Trim empty space and fit into a square with breathing room.
    bbox = composed.getbbox()
    if bbox:
        composed = composed.crop(bbox)
    composed.thumbnail((size - s(40), size - s(40)), Image.LANCZOS)
    final = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    final.paste(composed, ((size - composed.width) // 2, (size - composed.height) // 2), composed)

    output = io.BytesIO()
    final.save(output, format="PNG", optimize=True)
    return output.getvalue()


def ensure_garment_image(relative_path: str, category_slug: str, color_hex: str, seed: str = "") -> str:
    storage = get_storage()
    if storage.exists(relative_path):
        return relative_path
    data = draw_garment(category_slug, color_hex, seed)
    target = Path(relative_path)
    storage.save_bytes(data, ".png", str(target.parent), filename=target.name)
    return relative_path


def draw_demo_avatar(width: int = 720, height: int = 1040) -> bytes:
    canvas = Image.new("RGB", (width, height), (255, 247, 242))
    draw = ImageDraw.Draw(canvas)
    for y in range(height):
        blend = y / height
        color = (
            int(255 - blend * 12),
            int(247 - blend * 4),
            int(242 + blend * 8),
        )
        draw.line((0, y, width, y), fill=color)
    draw.ellipse((-120, 80, 260, 460), fill=(255, 221, 229))
    draw.ellipse((width - 240, 480, width + 120, 880), fill=(232, 223, 255))

    skin = (243, 213, 194)
    hair = (86, 70, 82)
    top = (196, 178, 232)
    bottom = (255, 244, 234)
    shoe = (57, 53, 66)

    # Legs and shoes
    draw.rounded_rectangle((292, 700, 350, 940), radius=28, fill=bottom, outline=(214, 200, 188), width=4)
    draw.rounded_rectangle((372, 700, 430, 940), radius=28, fill=bottom, outline=(214, 200, 188), width=4)
    draw.rounded_rectangle((270, 930, 352, 982), radius=24, fill=shoe)
    draw.rounded_rectangle((370, 930, 452, 982), radius=24, fill=shoe)

    # Torso + arms
    draw.rounded_rectangle((268, 430, 454, 720), radius=64, fill=top, outline=(166, 148, 205), width=5)
    draw.rounded_rectangle((222, 452, 268, 690), radius=22, fill=top, outline=(166, 148, 205), width=4)
    draw.rounded_rectangle((454, 452, 500, 690), radius=22, fill=top, outline=(166, 148, 205), width=4)
    draw.ellipse((222, 662, 264, 708), fill=skin)
    draw.ellipse((458, 662, 500, 708), fill=skin)

    # Neck + head
    draw.rounded_rectangle((338, 372, 384, 442), radius=18, fill=skin)
    draw.ellipse((292, 212, 430, 380), fill=skin)
    draw.chord((284, 180, 438, 360), start=180, end=360, fill=hair)
    draw.rounded_rectangle((282, 246, 312, 340), radius=16, fill=hair)
    draw.rounded_rectangle((410, 246, 440, 340), radius=16, fill=hair)
    draw.ellipse((326, 296, 340, 310), fill=(70, 60, 72))
    draw.ellipse((382, 296, 396, 310), fill=(70, 60, 72))
    draw.arc((340, 320, 382, 350), start=10, end=170, fill=(196, 124, 128), width=4)

    # Soft highlight + label
    draw.ellipse((500, 120, 620, 240), fill=(255, 233, 201))
    font = load_font(22)
    draw.text((36, height - 56), "Demo avatar • optional sample photo", font=font, fill=(128, 121, 133))

    output = io.BytesIO()
    canvas.save(output, format="JPEG", quality=90, optimize=True)
    return output.getvalue()
