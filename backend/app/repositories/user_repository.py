"""User and profile persistence helpers."""

from __future__ import annotations

from datetime import timedelta

from sqlalchemy import select
from sqlalchemy.orm import Session

from app.core.common import utcnow
from app.core.config import get_settings
from app.core.security import hash_token, new_guest_token
from app.models import BodyMeasurements, FashionPreferences, User, UserProfile, Wardrobe


def get_user_by_token(db: Session, token: str) -> User | None:
    token_hash = hash_token(token, get_settings().guest_token_secret)
    return db.scalar(select(User).where(User.guest_token_hash == token_hash))


def touch_user(db: Session, user: User) -> None:
    now = utcnow()
    if (now - user.last_seen_at) > timedelta(minutes=5):
        user.last_seen_at = now
        db.add(user)
        db.commit()


def create_guest(db: Session, display_name: str | None = None) -> tuple[User, str]:
    token = new_guest_token()
    user = User(guest_token_hash=hash_token(token, get_settings().guest_token_secret), is_guest=True)
    db.add(user)
    db.flush()

    profile = UserProfile(user_id=user.id, display_name=display_name or "Style Explorer")
    preferences = FashionPreferences(user_id=user.id)
    measurements = BodyMeasurements(user_id=user.id)
    wardrobe = Wardrobe(user_id=user.id)
    db.add_all([profile, preferences, measurements, wardrobe])
    db.commit()
    db.refresh(user)
    return user, token


def ensure_user_scaffolding(db: Session, user: User) -> None:
    """Repair profiles/preferences/wardrobe for users created by older code or seeds."""

    changed = False
    if user.profile is None:
        db.add(UserProfile(user_id=user.id))
        changed = True
    if user.preferences is None:
        db.add(FashionPreferences(user_id=user.id))
        changed = True
    if user.measurements is None:
        db.add(BodyMeasurements(user_id=user.id))
        changed = True
    if user.wardrobe is None:
        db.add(Wardrobe(user_id=user.id))
        changed = True
    if changed:
        db.commit()
        db.refresh(user)
