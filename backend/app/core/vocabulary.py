"""Shared vocabulary and category seed data used by services and the meta API."""

from __future__ import annotations

CATEGORIES = [
    {"slug": "tops", "name": "Tops", "sort_order": 10, "icon": "👕", "supports_outer_layer": False},
    {"slug": "bottoms", "name": "Bottoms", "sort_order": 20, "icon": "👖", "supports_outer_layer": False},
    {"slug": "dresses", "name": "Dresses", "sort_order": 30, "icon": "👗", "supports_outer_layer": False},
    {"slug": "outerwear", "name": "Outerwear", "sort_order": 40, "icon": "🧥", "supports_outer_layer": True},
    {"slug": "shoes", "name": "Shoes", "sort_order": 50, "icon": "👟", "supports_outer_layer": False},
    {"slug": "bags", "name": "Bags", "sort_order": 60, "icon": "👜", "supports_outer_layer": False},
    {"slug": "accessories", "name": "Accessories", "sort_order": 70, "icon": "💍", "supports_outer_layer": False},
]

CATEGORY_NAMES = {c["slug"]: c["name"] for c in CATEGORIES}
CATEGORY_ICONS = {c["slug"]: c["icon"] for c in CATEGORIES}

SEASONS = ["spring", "summer", "autumn", "winter"]

STYLES = [
    "minimal", "classic", "casual", "street", "romantic", "sporty",
    "elegant", "bohemian", "preppy", "edgy",
]

COLORS = [
    {"name": "cream", "hex": "#FFF7F2"},
    {"name": "soft pink", "hex": "#FFDDE5"},
    {"name": "lavender", "hex": "#E8DFFF"},
    {"name": "mint", "hex": "#DFF2E7"},
    {"name": "peach", "hex": "#FFE9C9"},
    {"name": "charcoal", "hex": "#393542"},
    {"name": "white", "hex": "#FFFFFF"},
    {"name": "black", "hex": "#1F1E24"},
    {"name": "beige", "hex": "#E8DCCB"},
    {"name": "denim blue", "hex": "#7C9BC4"},
    {"name": "sage", "hex": "#B9CDBA"},
    {"name": "terracotta", "hex": "#C97A5D"},
]

AGE_GROUPS = [
    {"value": "baby", "label": "Baby", "range": "0–5", "note": "A parent or guardian manages the profile"},
    {"value": "primary_school", "label": "Primary school", "range": "6–10", "note": "Simple visuals, guardian involved"},
    {"value": "middle_school", "label": "Middle school", "range": "11–14", "note": "Comfortable, age-appropriate styles"},
    {"value": "high_school", "label": "High school", "range": "15–17", "note": "Trend-aware and age-appropriate"},
    {"value": "young_adult", "label": "Young adult", "range": "18–30", "note": "Work, study, dating, parties, travel"},
    {"value": "middle_age", "label": "Middle age", "range": "31–59", "note": "Practical, versatile, occasion-aware"},
    {"value": "senior", "label": "Senior", "range": "60+", "note": "Readable text, clear controls, comfort"},
]

OCCASIONS = [
    {"value": "work", "label": "Work", "icon": "💼", "formality": [3, 4], "styles": ["classic", "minimal", "elegant"]},
    {"value": "school", "label": "School", "icon": "🎒", "formality": [1, 2], "styles": ["casual", "preppy", "sporty"]},
    {"value": "date", "label": "Date", "icon": "🌷", "formality": [3, 4], "styles": ["romantic", "elegant", "minimal"]},
    {"value": "party", "label": "Party", "icon": "🎉", "formality": [4, 5], "styles": ["elegant", "edgy", "romantic"]},
    {"value": "travel", "label": "Travel", "icon": "✈️", "formality": [1, 3], "styles": ["casual", "sporty", "minimal"]},
    {"value": "everyday", "label": "Everyday", "icon": "☕", "formality": [1, 3], "styles": ["casual", "minimal", "street"]},
    {"value": "formal", "label": "Formal event", "icon": "✨", "formality": [5, 5], "styles": ["elegant", "classic"]},
    {"value": "sport", "label": "Sport", "icon": "🏃", "formality": [1, 1], "styles": ["sporty"]},
]

FORMALITY_LEVELS = [
    {"value": 1, "label": "Very casual"},
    {"value": 2, "label": "Casual"},
    {"value": 3, "label": "Smart casual"},
    {"value": 4, "label": "Dressy"},
    {"value": 5, "label": "Formal"},
]

OCCASION_MAP = {o["value"]: o for o in OCCASIONS}

DISCLAIMER = (
    "AI Stylist suggestions and virtual try-on previews are visual simulations. "
    "They are not a guarantee of fit, size, fabric behaviour or exact appearance."
)

ONBOARDING_NOTE = (
    "Body measurements and photos are optional. You can keep using a sample avatar and "
    "still get recommendations based on weather, occasion and style preferences."
)
