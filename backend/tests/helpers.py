"""Shared test helpers: image generation and a usable wardrobe."""

from __future__ import annotations

import io

from PIL import Image, ImageDraw

from fastapi.testclient import TestClient


def make_image(
    width: int = 800,
    height: int = 1000,
    mode: str = "RGB",
    color=(240, 226, 236),
    with_shape: bool = True,
    format: str = "PNG",
) -> bytes:
    image = Image.new(mode, (width, height), color if mode != "RGBA" else color + (255,))
    if with_shape:
        draw = ImageDraw.Draw(image)
        draw.ellipse((width * 0.3, height * 0.12, width * 0.7, height * 0.42), fill=(243, 213, 194))
        draw.rounded_rectangle(
            (width * 0.25, height * 0.45, width * 0.75, height * 0.85),
            radius=int(width * 0.08),
            fill=(196, 178, 232),
        )
        draw.rectangle((width * 0.3, height * 0.02, width * 0.7, height * 0.08), fill=(120, 110, 130))
    output = io.BytesIO()
    image.save(output, format=format)
    return output.getvalue()


def upload_person(client: TestClient, headers: dict, **kwargs) -> dict:
    response = client.post(
        "/api/v1/uploads",
        headers=headers,
        params={"purpose": "person"},
        files={"file": ("portrait.png", make_image(**kwargs), "image/png")},
    )
    assert response.status_code == 201, response.text
    return response.json()


def add_item(client: TestClient, headers: dict, name: str, category: str, **overrides) -> dict:
    payload = {
        "name": name,
        "category_slug": category,
        "color_name": overrides.pop("color_name", "cream"),
        "color_hex": overrides.pop("color_hex", "#FFF7F2"),
        "style_tags": overrides.pop("style_tags", ["minimal", "casual"]),
        "formality": overrides.pop("formality", 2),
        "seasons": overrides.pop("seasons", ["spring", "summer", "autumn", "winter"]),
        "source_type": "real",
    }
    payload.update(overrides)
    response = client.post("/api/v1/wardrobe/items", headers=headers, json=payload)
    assert response.status_code == 201, response.text
    return response.json()


def build_wardrobe(client: TestClient, headers: dict) -> dict:
    """A small but complete capsule wardrobe for recommendation tests."""

    items = {
        "top_cream": add_item(
            client, headers, "Cream Tee", "tops", color_name="cream", color_hex="#FFF7F2",
            style_tags=["minimal", "casual"], formality=1, seasons=["summer"],
        ),
        "top_pink": add_item(
            client, headers, "Pink Silk Blouse", "tops", color_name="soft pink", color_hex="#FFDDE5",
            style_tags=["romantic", "elegant"], formality=3, seasons=["spring", "summer"],
        ),
        "top_knit": add_item(
            client, headers, "Lavender Knit", "tops", color_name="lavender", color_hex="#E8DFFF",
            style_tags=["minimal", "romantic"], formality=2, seasons=["autumn", "winter"],
        ),
        "bottom_cream": add_item(
            client, headers, "Cream Trousers", "bottoms", color_name="cream", color_hex="#FFF7F2",
            style_tags=["minimal", "elegant"], formality=3,
        ),
        "bottom_denim": add_item(
            client, headers, "Denim Jeans", "bottoms", color_name="denim blue", color_hex="#7C9BC4",
            style_tags=["casual", "street"], formality=1,
        ),
        "dress": add_item(
            client, headers, "Blush Wrap Dress", "dresses", color_name="soft pink", color_hex="#FFDDE5",
            style_tags=["romantic", "elegant"], formality=3, seasons=["spring", "summer"],
        ),
        "outer": add_item(
            client, headers, "Cream Trench", "outerwear", color_name="cream", color_hex="#FFF7F2",
            style_tags=["classic", "minimal"], formality=3, seasons=["spring", "autumn"],
        ),
        "shoes": add_item(
            client, headers, "White Sneakers", "shoes", color_name="white", color_hex="#FFFFFF",
            style_tags=["casual", "sporty"], formality=1,
        ),
        "heels": add_item(
            client, headers, "Black Heels", "shoes", color_name="black", color_hex="#1F1E24",
            style_tags=["elegant"], formality=4,
        ),
        "bag": add_item(
            client, headers, "Pink Mini Bag", "bags", color_name="soft pink", color_hex="#FFDDE5",
            style_tags=["romantic"], formality=3,
        ),
        "accessory": add_item(
            client, headers, "Pearl Clip", "accessories", color_name="white", color_hex="#FFFFFF",
            style_tags=["romantic"], formality=3,
        ),
    }
    return items


def generate_outfits(client: TestClient, headers: dict, **payload) -> dict:
    body = {"occasion": "date", "count": 6, **payload}
    response = client.post("/api/v1/stylist/generate", headers=headers, json=body)
    assert response.status_code == 200, response.text
    return response.json()
