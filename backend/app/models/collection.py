"""Favorites (saved outfits and saved try-on results)."""

from __future__ import annotations

from sqlalchemy import ForeignKey, String, UniqueConstraint
from sqlalchemy.orm import Mapped, mapped_column, relationship

from app.database.base import Base, TimestampMixin, UuidMixin


class Favorite(UuidMixin, TimestampMixin, Base):
    __tablename__ = "favorites"
    __table_args__ = (
        UniqueConstraint("user_id", "outfit_id", name="uq_favorite_outfit"),
        UniqueConstraint("user_id", "tryon_result_id", name="uq_favorite_tryon"),
    )

    user_id: Mapped[str] = mapped_column(ForeignKey("users.id", ondelete="CASCADE"), index=True, nullable=False)
    kind: Mapped[str] = mapped_column(String(16), default="outfit", nullable=False)  # outfit | tryon
    outfit_id: Mapped[str | None] = mapped_column(ForeignKey("outfits.id", ondelete="CASCADE"), nullable=True)
    tryon_result_id: Mapped[str | None] = mapped_column(
        ForeignKey("tryon_results.id", ondelete="CASCADE"), nullable=True
    )

    user: Mapped["User"] = relationship(back_populates="favorites")  # noqa: F821
    outfit: Mapped["Outfit | None"] = relationship()  # noqa: F821
    tryon_result: Mapped["TryOnResult | None"] = relationship()  # noqa: F821
