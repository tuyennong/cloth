"""Online catalog entries (licensed/mock data for the prototype)."""

from __future__ import annotations

from sqlalchemy import Boolean, Float, Integer, JSON, String, Text
from sqlalchemy.orm import Mapped, mapped_column

from app.database.base import Base, TimestampMixin, UuidMixin


class CatalogItem(UuidMixin, TimestampMixin, Base):
    __tablename__ = "catalog_items"

    external_id: Mapped[str] = mapped_column(String(64), unique=True, index=True, nullable=False)
    brand: Mapped[str] = mapped_column(String(80), nullable=False)
    title: Mapped[str] = mapped_column(String(140), nullable=False)
    description: Mapped[str | None] = mapped_column(Text, nullable=True)
    category_slug: Mapped[str] = mapped_column(String(32), index=True, nullable=False)
    color_name: Mapped[str] = mapped_column(String(40), default="neutral", nullable=False)
    color_hex: Mapped[str] = mapped_column(String(9), default="#D8D2CE", nullable=False)
    pattern: Mapped[str] = mapped_column(String(32), default="solid", nullable=False)
    seasons: Mapped[list] = mapped_column(JSON, default=list, nullable=False)
    style_tags: Mapped[list] = mapped_column(JSON, default=list, nullable=False)
    formality: Mapped[int] = mapped_column(Integer, default=3, nullable=False)
    price: Mapped[float] = mapped_column(Float, default=0.0, nullable=False)
    currency: Mapped[str] = mapped_column(String(8), default="USD", nullable=False)
    image_path: Mapped[str | None] = mapped_column(String(255), nullable=True)
    product_url: Mapped[str | None] = mapped_column(String(500), nullable=True)
    available: Mapped[bool] = mapped_column(Boolean, default=True, nullable=False)
