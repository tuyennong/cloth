"""Idempotent reference data and demo-content seeding.

Run ``python -m app.database.seed --demo`` to create a demo guest and print its
token.  The API also calls ``seed_reference_data`` on startup so categories and
the mock catalog always exist.
"""

from __future__ import annotations

import argparse

from sqlalchemy import func, select
from sqlalchemy.orm import Session

from app.core.security import mask_token
from app.core.storage import get_storage
from app.core.vocabulary import CATEGORIES
from app.database.session import get_session_factory
from app.models import CatalogItem, ClothingCategory, ClothingItem, User
from app.repositories import user_repository, wardrobe_repository
from app.services.garment_art import draw_demo_avatar, ensure_garment_image

CATALOG = [
    # tops
    {"external_id": "cloud-cotton-tee", "brand": "Mellow Muse", "title": "Cloud Cotton Tee", "category_slug": "tops", "color_name": "cream", "color_hex": "#FFF7F2", "pattern": "solid", "seasons": ["summer", "spring"], "style_tags": ["casual", "minimal"], "formality": 1, "price": 32.0, "description": "Airy organic cotton with a relaxed crew neck."},
    {"external_id": "lilac-knit-sweater", "brand": "Petal & Pine", "title": "Lilac Knit Sweater", "category_slug": "tops", "color_name": "lavender", "color_hex": "#E8DFFF", "pattern": "solid", "seasons": ["autumn", "winter"], "style_tags": ["romantic", "minimal"], "formality": 2, "price": 68.0, "description": "Soft brushed knit with gently dropped shoulders."},
    {"external_id": "blush-silk-blouse", "brand": "Atelier Lune", "title": "Blush Silk Blouse", "category_slug": "tops", "color_name": "soft pink", "color_hex": "#FFDDE5", "pattern": "solid", "seasons": ["spring", "summer"], "style_tags": ["elegant", "romantic"], "formality": 3, "price": 89.0, "description": "Fluid silk-touch fabric with covered buttons."},
    {"external_id": "ivory-oxford-shirt", "brand": "Studio Sora", "title": "Ivory Oxford Shirt", "category_slug": "tops", "color_name": "white", "color_hex": "#FFFFFF", "pattern": "solid", "seasons": ["spring", "summer", "autumn", "winter"], "style_tags": ["classic", "minimal"], "formality": 4, "price": 74.0, "description": "Crisp cotton Oxford that works from desk to dinner."},
    {"external_id": "sage-linen-shirt", "brand": "Linen Loft", "title": "Sage Linen Shirt", "category_slug": "tops", "color_name": "sage", "color_hex": "#B9CDBA", "pattern": "solid", "seasons": ["summer"], "style_tags": ["minimal", "casual"], "formality": 2, "price": 59.0, "description": "Washed linen in a soft, earthy green."},
    {"external_id": "striped-boat-neck", "brand": "Mint Condition", "title": "Striped Boat-Neck Top", "category_slug": "tops", "color_name": "white", "color_hex": "#FFFFFF", "pattern": "striped", "seasons": ["spring", "summer"], "style_tags": ["classic", "preppy"], "formality": 2, "price": 45.0, "description": "Fine stripes with a clean boat neckline."},
    # bottoms
    {"external_id": "cream-wide-leg-trousers", "brand": "Atelier Lune", "title": "Cream Wide-Leg Trousers", "category_slug": "bottoms", "color_name": "cream", "color_hex": "#FFF7F2", "pattern": "solid", "seasons": ["spring", "summer", "autumn"], "style_tags": ["minimal", "elegant"], "formality": 3, "price": 96.0, "description": "High-rise tailored trousers with a fluid drape."},
    {"external_id": "denim-mom-jeans", "brand": "Studio Sora", "title": "Denim Mom Jeans", "category_slug": "bottoms", "color_name": "denim blue", "color_hex": "#7C9BC4", "pattern": "solid", "seasons": ["spring", "summer", "autumn", "winter"], "style_tags": ["casual", "street"], "formality": 1, "price": 78.0, "description": "Straight-leg denim with a comfortable mid rise."},
    {"external_id": "charcoal-tailored-pants", "brand": "Mellow Muse", "title": "Charcoal Tailored Pants", "category_slug": "bottoms", "color_name": "charcoal", "color_hex": "#393542", "pattern": "solid", "seasons": ["autumn", "winter"], "style_tags": ["classic"], "formality": 4, "price": 105.0, "description": "Sharp pleats and a clean ankle-length cut."},
    {"external_id": "peach-pleated-skirt", "brand": "Petal & Pine", "title": "Peach Pleated Midi Skirt", "category_slug": "bottoms", "color_name": "peach", "color_hex": "#FFE9C9", "pattern": "solid", "seasons": ["spring", "summer"], "style_tags": ["romantic", "elegant"], "formality": 3, "price": 64.0, "description": "Sun-washed pleats that move beautifully."},
    {"external_id": "mint-cargo-pants", "brand": "Mint Condition", "title": "Mint Cargo Pants", "category_slug": "bottoms", "color_name": "mint", "color_hex": "#DFF2E7", "pattern": "solid", "seasons": ["summer"], "style_tags": ["street", "casual"], "formality": 1, "price": 58.0, "description": "Lightweight cargos with soft utility pockets."},
    # dresses
    {"external_id": "blush-wrap-dress", "brand": "Atelier Lune", "title": "Blush Wrap Dress", "category_slug": "dresses", "color_name": "soft pink", "color_hex": "#FFDDE5", "pattern": "solid", "seasons": ["spring", "summer"], "style_tags": ["romantic", "elegant"], "formality": 3, "price": 128.0, "description": "A floaty wrap silhouette with a tie waist."},
    {"external_id": "lavender-slip-dress", "brand": "Studio Sora", "title": "Lavender Slip Dress", "category_slug": "dresses", "color_name": "lavender", "color_hex": "#E8DFFF", "pattern": "solid", "seasons": ["summer"], "style_tags": ["elegant", "minimal"], "formality": 4, "price": 142.0, "description": "Bias-cut satin with delicate adjustable straps."},
    {"external_id": "mint-day-dress", "brand": "Petal & Pine", "title": "Mint Day Dress", "category_slug": "dresses", "color_name": "mint", "color_hex": "#DFF2E7", "pattern": "solid", "seasons": ["summer"], "style_tags": ["casual", "bohemian"], "formality": 2, "price": 84.0, "description": "Easy cotton dress with a softly gathered waist."},
    {"external_id": "noir-column-dress", "brand": "Atelier Lune", "title": "Noir Column Dress", "category_slug": "dresses", "color_name": "black", "color_hex": "#1F1E24", "pattern": "solid", "seasons": ["spring", "summer", "autumn", "winter"], "style_tags": ["elegant"], "formality": 5, "price": 189.0, "description": "A floor-skimming column for evening plans."},
    # outerwear
    {"external_id": "cream-trench-coat", "brand": "Mellow Muse", "title": "Cream Trench Coat", "category_slug": "outerwear", "color_name": "cream", "color_hex": "#FFF7F2", "pattern": "solid", "seasons": ["spring", "autumn"], "style_tags": ["classic"], "formality": 3, "price": 178.0, "description": "Classic double-breasted trench in soft twill."},
    {"external_id": "lilac-cropped-cardigan", "brand": "Petal & Pine", "title": "Lilac Cropped Cardigan", "category_slug": "outerwear", "color_name": "lavender", "color_hex": "#E8DFFF", "pattern": "solid", "seasons": ["spring", "autumn"], "style_tags": ["romantic"], "formality": 2, "price": 62.0, "description": "Fine-knit cardigan with pearlescent buttons."},
    {"external_id": "charcoal-wool-blazer", "brand": "Studio Sora", "title": "Charcoal Wool Blazer", "category_slug": "outerwear", "color_name": "charcoal", "color_hex": "#393542", "pattern": "solid", "seasons": ["autumn", "winter"], "style_tags": ["classic"], "formality": 4, "price": 156.0, "description": "Single-breasted wool blend with a soft shoulder."},
    {"external_id": "peach-puffer-vest", "brand": "Mint Condition", "title": "Peach Puffer Vest", "category_slug": "outerwear", "color_name": "peach", "color_hex": "#FFE9C9", "pattern": "solid", "seasons": ["winter"], "style_tags": ["sporty", "casual"], "formality": 2, "price": 88.0, "description": "Lightly padded vest for brisk mornings."},
    # shoes
    {"external_id": "white-leather-sneakers", "brand": "Mellow Muse", "title": "White Leather Sneakers", "category_slug": "shoes", "color_name": "white", "color_hex": "#FFFFFF", "pattern": "solid", "seasons": ["spring", "summer", "autumn", "winter"], "style_tags": ["casual", "sporty"], "formality": 1, "price": 82.0, "description": "Minimal court sneakers with cushioned soles."},
    {"external_id": "nude-ballet-flats", "brand": "Atelier Lune", "title": "Nude Ballet Flats", "category_slug": "shoes", "color_name": "beige", "color_hex": "#E8DCCB", "pattern": "solid", "seasons": ["spring", "summer", "autumn"], "style_tags": ["minimal", "romantic"], "formality": 2, "price": 72.0, "description": "Soft square-toe flats with a padded insole."},
    {"external_id": "black-block-heels", "brand": "Studio Sora", "title": "Black Block Heels", "category_slug": "shoes", "color_name": "black", "color_hex": "#1F1E24", "pattern": "solid", "seasons": ["spring", "summer", "autumn", "winter"], "style_tags": ["elegant"], "formality": 4, "price": 96.0, "description": "Steady block heel with a pointed toe."},
    {"external_id": "tan-ankle-boots", "brand": "Linen Loft", "title": "Tan Ankle Boots", "category_slug": "shoes", "color_name": "terracotta", "color_hex": "#C97A5D", "pattern": "solid", "seasons": ["autumn", "winter"], "style_tags": ["classic"], "formality": 3, "price": 118.0, "description": "Water-resistant leather boots with a low heel."},
    # bags
    {"external_id": "mini-pink-shoulder-bag", "brand": "Petal & Pine", "title": "Mini Pink Shoulder Bag", "category_slug": "bags", "color_name": "soft pink", "color_hex": "#FFDDE5", "pattern": "solid", "seasons": ["spring", "summer", "autumn", "winter"], "style_tags": ["romantic", "elegant"], "formality": 3, "price": 74.0, "description": "Compact shoulder bag with a gold-tone clasp."},
    {"external_id": "cream-tote-bag", "brand": "Mint Condition", "title": "Cream Canvas Tote", "category_slug": "bags", "color_name": "cream", "color_hex": "#FFF7F2", "pattern": "solid", "seasons": ["spring", "summer", "autumn", "winter"], "style_tags": ["minimal", "casual"], "formality": 2, "price": 66.0, "description": "Roomy everyday tote with an inner pocket."},
    # accessories
    {"external_id": "pearl-hair-clip", "brand": "Petal & Pine", "title": "Pearl Hair Clip", "category_slug": "accessories", "color_name": "white", "color_hex": "#FFFFFF", "pattern": "solid", "seasons": ["spring", "summer", "autumn", "winter"], "style_tags": ["romantic"], "formality": 3, "price": 24.0, "description": "Hand-set pearls on a soft gold clip."},
    {"external_id": "gold-hoop-earrings", "brand": "Atelier Lune", "title": "Gold Hoop Earrings", "category_slug": "accessories", "color_name": "gold", "color_hex": "#E7C27D", "pattern": "solid", "seasons": ["spring", "summer", "autumn", "winter"], "style_tags": ["elegant", "minimal"], "formality": 3, "price": 38.0, "description": "Everyday hoops with a brushed finish."},
    {"external_id": "mint-cotton-cap", "brand": "Mint Condition", "title": "Mint Cotton Cap", "category_slug": "accessories", "color_name": "mint", "color_hex": "#DFF2E7", "pattern": "solid", "seasons": ["summer", "spring"], "style_tags": ["sporty", "casual"], "formality": 1, "price": 22.0, "description": "Washed cotton cap with an adjustable strap."},
]

DEMO_ITEMS = [
    "cloud-cotton-tee", "lilac-knit-sweater", "blush-silk-blouse", "ivory-oxford-shirt",
    "sage-linen-shirt", "cream-wide-leg-trousers", "denim-mom-jeans", "charcoal-tailored-pants",
    "peach-pleated-skirt", "blush-wrap-dress", "lavender-slip-dress", "mint-day-dress",
    "cream-trench-coat", "lilac-cropped-cardigan", "charcoal-wool-blazer",
    "white-leather-sneakers", "nude-ballet-flats", "black-block-heels", "tan-ankle-boots",
    "mini-pink-shoulder-bag", "cream-tote-bag", "pearl-hair-clip", "gold-hoop-earrings",
]

DEMO_CATALOG_SAVED = ["noir-column-dress", "peach-puffer-vest", "mint-cotton-cap"]


def seed_reference_data(db: Session) -> dict:
    """Create categories and the mock catalog, including generated artwork."""

    created_categories = 0
    for entry in CATEGORIES:
        existing = db.scalar(select(ClothingCategory).where(ClothingCategory.slug == entry["slug"]))
        if existing is None:
            db.add(ClothingCategory(**entry))
            created_categories += 1
    db.commit()

    created_catalog = 0
    for entry in CATALOG:
        existing = db.scalar(select(CatalogItem).where(CatalogItem.external_id == entry["external_id"]))
        if existing is not None:
            continue
        image_path = f"seed/catalog/{entry['external_id']}.png"
        ensure_garment_image(image_path, entry["category_slug"], entry["color_hex"], entry["external_id"])
        db.add(
            CatalogItem(
                **entry,
                image_path=image_path,
                product_url=f"https://example.com/catalog/{entry['external_id']}",
                available=True,
            )
        )
        created_catalog += 1
    db.commit()
    return {"categories_created": created_categories, "catalog_created": created_catalog}


def demo_person_path(user_id: str) -> str:
    path = f"person/{user_id}/demo-avatar.jpg"
    storage = get_storage()
    if not storage.exists(path):
        storage.save_bytes(draw_demo_avatar(), ".jpg", f"person/{user_id}", filename="demo-avatar.jpg")
    return path


def seed_demo_wardrobe(db: Session, user: User) -> bool:
    """Give a guest a curated wardrobe, preferences and a demo avatar."""

    seed_reference_data(db)
    wardrobe = wardrobe_repository.get_or_create_wardrobe(db, user.id)
    existing = db.scalar(select(func.count()).select_from(ClothingItem).where(ClothingItem.user_id == user.id))
    if existing and existing > 0:
        return False

    catalog_by_external = {
        item.external_id: item for item in db.scalars(select(CatalogItem)).all()
    }

    for external_id in DEMO_ITEMS:
        entry = next((row for row in CATALOG if row["external_id"] == external_id), None)
        if not entry:
            continue
        image_path = f"seed/garments/{external_id}.png"
        ensure_garment_image(image_path, entry["category_slug"], entry["color_hex"], external_id)
        db.add(
            ClothingItem(
                user_id=user.id,
                wardrobe_id=wardrobe.id,
                category_slug=entry["category_slug"],
                name=entry["title"],
                image_path=image_path,
                color_name=entry["color_name"],
                color_hex=entry["color_hex"],
                pattern=entry["pattern"],
                seasons=list(entry["seasons"]),
                style_tags=list(entry["style_tags"]),
                formality=entry["formality"],
                source_type="real",
                brand=entry["brand"],
                price=None,
                currency="USD",
                notes="Demo wardrobe item. Replace with your own photos any time.",
            )
        )

    for external_id in DEMO_CATALOG_SAVED:
        catalog_item = catalog_by_external.get(external_id)
        if not catalog_item:
            continue
        db.add(
            ClothingItem(
                user_id=user.id,
                wardrobe_id=wardrobe.id,
                category_slug=catalog_item.category_slug,
                catalog_item_id=catalog_item.id,
                name=catalog_item.title,
                image_path=catalog_item.image_path,
                color_name=catalog_item.color_name,
                color_hex=catalog_item.color_hex,
                pattern=catalog_item.pattern,
                seasons=list(catalog_item.seasons),
                style_tags=list(catalog_item.style_tags),
                formality=catalog_item.formality,
                source_type="catalog",
                brand=catalog_item.brand,
                price=catalog_item.price,
                currency=catalog_item.currency,
                product_url=catalog_item.product_url,
                notes="Saved from the virtual catalog — not owned yet.",
            )
        )

    if user.profile:
        user.profile.display_name = user.profile.display_name if user.profile.display_name != "Style Explorer" else "Mia"
        user.profile.age_group = "young_adult"
        user.profile.location_name = "Ho Chi Minh City"
        user.profile.latitude = user.profile.latitude or 10.7769
        user.profile.longitude = user.profile.longitude or 106.7009
        user.profile.onboarding_completed = True
        user.profile.avatar_path = demo_person_path(user.id)
        db.add(user.profile)

    if user.preferences:
        user.preferences.styles = ["minimal", "romantic"]
        user.preferences.favorite_colors = ["soft pink", "cream", "lavender"]
        user.preferences.avoid_colors = []
        user.preferences.preferred_formality = 3
        user.preferences.comfort_priority = 3
        user.preferences.include_catalog = True
        db.add(user.preferences)

    if user.measurements:
        user.measurements.height_cm = 165
        user.measurements.preferred_fit = "regular"
        user.measurements.shoe_size = 37.5
        db.add(user.measurements)

    db.commit()
    return True


def main() -> None:
    parser = argparse.ArgumentParser(description="Seed reference data and demo content")
    parser.add_argument("--demo", action="store_true", help="Create a demo guest and print its token")
    parser.add_argument("--name", default="Mia", help="Demo display name")
    args = parser.parse_args()

    from app.database.session import get_engine
    from app.database.base import Base
    import app.models  # noqa: F401 - register models

    Base.metadata.create_all(bind=get_engine())
    db = get_session_factory()()
    try:
        result = seed_reference_data(db)
        print(f"Reference data ready: {result}")
        if args.demo:
            user, token = user_repository.create_guest(db, display_name=args.name)
            seeded = seed_demo_wardrobe(db, user)
            print("Demo guest created")
            print(f"  user_id     : {user.id}")
            print(f"  guest_token : {token}")
            print(f"  masked      : {mask_token(token)}")
            print(f"  wardrobe    : {'seeded' if seeded else 'existing'}")
            print("Use header  X-Guest-Token: <guest_token>  against http://127.0.0.1:8000/api/v1")
    finally:
        db.close()


if __name__ == "__main__":
    main()
