"""Static vocabulary for UI pickers."""

from __future__ import annotations

from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session

from app.core.vocabulary import (
    AGE_GROUPS,
    COLORS,
    DISCLAIMER,
    FORMALITY_LEVELS,
    OCCASIONS,
    ONBOARDING_NOTE,
    STYLES,
)
from app.database.session import get_db
from app.models import ClothingCategory
from app.repositories import wardrobe_repository
from app.schemas.common import CategoryOut, MetaOut
from sqlalchemy import select

router = APIRouter(tags=["meta"])


@router.get("/meta", response_model=MetaOut)
def get_meta(db: Session = Depends(get_db)):
    categories = wardrobe_repository.list_categories(db)
    if not categories:
        categories = list(db.scalars(select(ClothingCategory).order_by(ClothingCategory.sort_order)))

    return {
        "age_groups": AGE_GROUPS,
        "occasions": OCCASIONS,
        "styles": STYLES,
        "colors": COLORS,
        "categories": [
            {
                "slug": category.slug,
                "name": category.name,
                "icon": category.icon,
                "sort_order": category.sort_order,
                "supports_outer_layer": category.supports_outer_layer,
            }
            for category in categories
        ],
        "formality_levels": FORMALITY_LEVELS,
        "disclaimer": DISCLAIMER + " " + ONBOARDING_NOTE,
    }
