"""Try-on session persistence helpers."""

from __future__ import annotations

from datetime import datetime

from sqlalchemy import func, select
from sqlalchemy.orm import Session, selectinload

from app.models import TryOnResult, TryOnSession


def count_sessions_since(db: Session, user_id: str, since: datetime) -> int:
    return db.scalar(
        select(func.count()).where(TryOnSession.user_id == user_id, TryOnSession.created_at >= since)
    ) or 0


def get_session(db: Session, user_id: str, session_id: str) -> TryOnSession | None:
    return db.scalar(
        select(TryOnSession)
        .where(TryOnSession.id == session_id, TryOnSession.user_id == user_id)
        .options(selectinload(TryOnSession.results))
    )


def list_sessions(db: Session, user_id: str, limit: int = 20) -> list[TryOnSession]:
    return list(
        db.scalars(
            select(TryOnSession)
            .where(TryOnSession.user_id == user_id)
            .options(selectinload(TryOnSession.results))
            .order_by(TryOnSession.created_at.desc())
            .limit(limit)
        )
    )


def get_result(db: Session, user_id: str, result_id: str) -> TryOnResult | None:
    return db.scalar(
        select(TryOnResult)
        .join(TryOnSession, TryOnSession.id == TryOnResult.session_id)
        .where(TryOnResult.id == result_id, TryOnSession.user_id == user_id)
        .options(selectinload(TryOnResult.session))
    )


def saved_results(db: Session, user_id: str, limit: int = 50) -> list[TryOnResult]:
    return list(
        db.scalars(
            select(TryOnResult)
            .join(TryOnSession, TryOnSession.id == TryOnResult.session_id)
            .where(
                TryOnSession.user_id == user_id,
                TryOnResult.is_saved.is_(True),
                TryOnResult.deleted_at.is_(None),
            )
            .options(selectinload(TryOnResult.session))
            .order_by(TryOnResult.created_at.desc())
            .limit(limit)
        )
    )
