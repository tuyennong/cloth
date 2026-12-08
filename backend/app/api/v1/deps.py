"""Request dependencies."""

from __future__ import annotations

from fastapi import Depends, Header, status
from sqlalchemy.orm import Session

from app.core.errors import AppError
from app.database.session import get_db
from app.models import User
from app.repositories import user_repository


def get_current_user(
    x_guest_token: str | None = Header(default=None, alias="X-Guest-Token"),
    db: Session = Depends(get_db),
) -> User:
    if not x_guest_token:
        raise AppError(
            status.HTTP_401_UNAUTHORIZED,
            "UNAUTHENTICATED",
            "Create a guest session first: POST /api/v1/auth/guest",
        )
    user = user_repository.get_user_by_token(db, x_guest_token)
    if user is None:
        raise AppError(
            status.HTTP_401_UNAUTHORIZED,
            "INVALID_SESSION",
            "This guest session is not valid anymore. Create a new guest session.",
        )
    user_repository.ensure_user_scaffolding(db, user)
    user_repository.touch_user(db, user)
    return user


def get_optional_user(
    x_guest_token: str | None = Header(default=None, alias="X-Guest-Token"),
    db: Session = Depends(get_db),
) -> User | None:
    if not x_guest_token:
        return None
    return user_repository.get_user_by_token(db, x_guest_token)
