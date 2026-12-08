"""Wardrobe, clothing categories and clothing items."""

from __future__ import annotations

from sqlalchemy import Boolean, Float, ForeignKey, Integer, JSON, String, Text
from sqlalchemy.orm import Mapped, mapped_column, relationship

from app.database.base import Base, TimestampMixin, UuidMixin


class Wardrobe(UuidMixin, TimestampMixin, Base):
    __tablename__ = "wardrobes"

    user_id: Mapped[str] = mapped_column(ForeignKey("users.id", ondelete="CASCADE"), unique=True, nullable=False)
    name: Mapped[str] = mapped_column(String(80), default="My Wardrobe", nullable=False)

    user: Mapped["User"] = relationship(back_populates="wardrobe")  # noqa: F821
    items: Mapped[list["ClothingItem"]] = relationship(back_populates="wardrobe", cascade="all, delete-orphan")


class ClothingCategory(UuidMixin, TimestampMixin, Base):
    __tablename__ = "clothing_categories"

    slug: Mapped[str] = mapped_column(String(32), unique=True, index=True, nullable=False)
    name: Mapped[str] = mapped_column(String(60), nullable=False)
    sort_order: Mapped[int] = mapped_column(Integer, default=0, nullable=False)
    icon: Mapped[str] = mapped_column(String(16), default="👕", nullable=False)
    supports_outer_layer: Mapped[bool] = mapped_column(Boolean, default=False, nullable=False)


class ClothingItem(UuidMixin, TimestampMixin, Base):
    __tablename__ = "clothing_items"

    user_id: Mapped[str] = mapped_column(ForeignKey("users.id", ondelete="CASCADE"), index=True, nullable=False)
    wardrobe_id: Mapped[str] = mapped_column(ForeignKey("wardrobes.id", ondelete="CASCADE"), index=True, nullable=False)
    category_slug: Mapped[str] = mapped_column(
        ForeignKey("clothing_categories.slug", ondelete="RESTRICT"), index=True, nullable=False
    )
    catalog_item_id: Mapped[str | None] = mapped_column(
        ForeignKey("catalog_items.id", ondelete="SET NULL"), nullable=True
    )

    name: Mapped[str] = mapped_column(String(120), nullable=False)
    image_path: Mapped[str | None] = mapped_column(String(255), nullable=True)
    color_name: Mapped[str] = mapped_column(String(40), default="neutral", nullable=False)
    color_hex: Mapped[str] = mapped_column(String(9), default="#D8D2CE", nullable=False)
    pattern: Mapped[str] = mapped_column(String(32), default="solid", nullable=False)
    seasons: Mapped[list] = mapped_column(JSON, default=lambda: ["spring", "summer", "autumn", "winter"], nullable=False)
    style_tags: Mapped[list] = mapped_column(JSON, default=list, nullable=False)
    formality: Mapped[int] = mapped_column(Integer, default=3, nullable=False)
    source_type: Mapped[str] = mapped_column(String(16), default="real", nullable=False)  # real | catalog | virtual
    brand: Mapped[str | None] = mapped_column(String(80), nullable=True)
    price: Mapped[float | None] = mapped_column(Float, nullable=True)
    currency: Mapped[str] = mapped_column(String(8), default="USD", nullable=False)
    product_url: Mapped[str | None] = mapped_column(String(500), nullable=True)
    notes: Mapped[str | None] = mapped_column(Text, nullable=True)
    is_archived: Mapped[bool] = mapped_column(Boolean, default=False, nullable=False)

    user: Mapped["User"] = relationship(back_populates="clothing_items")  # noqa: F821
    wardrobe: Mapped[Wardrobe] = relationship(back_populates="items")
    category: Mapped[ClothingCategory] = relationship(lazy="joined")
    catalog_item: Mapped["CatalogItem | None"] = relationship(lazy="joined")  # noqa: F821
