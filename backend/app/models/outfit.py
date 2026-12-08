"""Outfits, outfit items and stylist recommendations."""

from __future__ import annotations

from sqlalchemy import Boolean, Float, ForeignKey, Integer, JSON, String, Text
from sqlalchemy.orm import Mapped, mapped_column, relationship

from app.database.base import Base, TimestampMixin, UuidMixin


class Outfit(UuidMixin, TimestampMixin, Base):
    __tablename__ = "outfits"

    user_id: Mapped[str] = mapped_column(ForeignKey("users.id", ondelete="CASCADE"), index=True, nullable=False)
    name: Mapped[str] = mapped_column(String(120), default="Outfit", nullable=False)
    occasion: Mapped[str] = mapped_column(String(32), default="everyday", nullable=False)
    style: Mapped[str] = mapped_column(String(32), default="casual", nullable=False)
    formality_target: Mapped[int] = mapped_column(Integer, default=3, nullable=False)
    explanation: Mapped[str | None] = mapped_column(Text, nullable=True)
    score: Mapped[float] = mapped_column(Float, default=0.0, nullable=False)
    weather: Mapped[dict] = mapped_column(JSON, default=dict, nullable=False)
    preview_path: Mapped[str | None] = mapped_column(String(255), nullable=True)
    source: Mapped[str] = mapped_column(String(16), default="stylist", nullable=False)
    is_saved: Mapped[bool] = mapped_column(Boolean, default=False, nullable=False)

    user: Mapped["User"] = relationship(back_populates="outfits")  # noqa: F821
    items: Mapped[list["OutfitItem"]] = relationship(
        back_populates="outfit", cascade="all, delete-orphan", order_by="OutfitItem.position"
    )
    recommendations: Mapped[list["Recommendation"]] = relationship(back_populates="outfit")


class OutfitItem(UuidMixin, Base):
    __tablename__ = "outfit_items"

    outfit_id: Mapped[str] = mapped_column(ForeignKey("outfits.id", ondelete="CASCADE"), index=True, nullable=False)
    slot: Mapped[str] = mapped_column(String(16), nullable=False)  # top | bottom | dress | outerwear | shoes | bag | accessory
    position: Mapped[int] = mapped_column(Integer, default=0, nullable=False)
    clothing_item_id: Mapped[str | None] = mapped_column(
        ForeignKey("clothing_items.id", ondelete="SET NULL"), nullable=True
    )
    catalog_item_id: Mapped[str | None] = mapped_column(ForeignKey("catalog_items.id", ondelete="SET NULL"), nullable=True)
    snapshot: Mapped[dict] = mapped_column(JSON, default=dict, nullable=False)

    outfit: Mapped[Outfit] = relationship(back_populates="items")


class Recommendation(UuidMixin, TimestampMixin, Base):
    __tablename__ = "recommendations"

    user_id: Mapped[str] = mapped_column(ForeignKey("users.id", ondelete="CASCADE"), index=True, nullable=False)
    outfit_id: Mapped[str | None] = mapped_column(ForeignKey("outfits.id", ondelete="SET NULL"), nullable=True)
    occasion: Mapped[str] = mapped_column(String(32), nullable=False)
    style: Mapped[str] = mapped_column(String(32), nullable=False)
    context: Mapped[dict] = mapped_column(JSON, default=dict, nullable=False)
    score: Mapped[float] = mapped_column(Float, default=0.0, nullable=False)
    rank: Mapped[int] = mapped_column(Integer, default=0, nullable=False)
    explanation: Mapped[str | None] = mapped_column(Text, nullable=True)
    feedback: Mapped[str | None] = mapped_column(String(16), nullable=True)  # like | dislike

    user: Mapped["User"] = relationship(back_populates="recommendations")  # noqa: F821
    outfit: Mapped[Outfit | None] = relationship(back_populates="recommendations")
