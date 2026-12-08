"""Virtual try-on sessions and results."""

from __future__ import annotations

from datetime import datetime

from sqlalchemy import Boolean, DateTime, ForeignKey, JSON, String, Text
from sqlalchemy.orm import Mapped, mapped_column, relationship

from app.database.base import Base, TimestampMixin, UuidMixin

SESSION_STATUSES = ("queued", "validating", "processing", "completed", "failed", "cancelled")


class TryOnSession(UuidMixin, TimestampMixin, Base):
    __tablename__ = "tryon_sessions"

    user_id: Mapped[str] = mapped_column(ForeignKey("users.id", ondelete="CASCADE"), index=True, nullable=False)
    outfit_id: Mapped[str | None] = mapped_column(ForeignKey("outfits.id", ondelete="SET NULL"), nullable=True)
    person_image_path: Mapped[str] = mapped_column(String(255), nullable=False)
    garment_snapshot: Mapped[list] = mapped_column(JSON, default=list, nullable=False)
    provider: Mapped[str] = mapped_column(String(32), default="mock", nullable=False)
    status: Mapped[str] = mapped_column(String(16), default="queued", index=True, nullable=False)
    quality: Mapped[dict] = mapped_column(JSON, default=dict, nullable=False)
    error_code: Mapped[str | None] = mapped_column(String(48), nullable=True)
    error_message: Mapped[str | None] = mapped_column(Text, nullable=True)
    started_at: Mapped[datetime | None] = mapped_column(DateTime, nullable=True)
    completed_at: Mapped[datetime | None] = mapped_column(DateTime, nullable=True)

    user: Mapped["User"] = relationship(back_populates="tryon_sessions")  # noqa: F821
    results: Mapped[list["TryOnResult"]] = relationship(
        back_populates="session", cascade="all, delete-orphan", order_by="TryOnResult.created_at.desc()"
    )


class TryOnResult(UuidMixin, TimestampMixin, Base):
    __tablename__ = "tryon_results"

    session_id: Mapped[str] = mapped_column(ForeignKey("tryon_sessions.id", ondelete="CASCADE"), index=True, nullable=False)
    image_path: Mapped[str] = mapped_column(String(255), nullable=False)
    quality: Mapped[dict] = mapped_column(JSON, default=dict, nullable=False)
    is_saved: Mapped[bool] = mapped_column(Boolean, default=False, nullable=False)
    deleted_at: Mapped[datetime | None] = mapped_column(DateTime, nullable=True)

    session: Mapped[TryOnSession] = relationship(back_populates="results")
