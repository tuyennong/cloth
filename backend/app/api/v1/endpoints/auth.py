"""Guest-mode authentication."""

from __future__ import annotations

from fastapi import APIRouter, Depends, status
from sqlalchemy.orm import Session

from app.api.v1.deps import get_current_user
from app.core.config import get_settings
from app.core.storage import get_storage
from app.core.vocabulary import DISCLAIMER
from app.database.seed import seed_demo_wardrobe
from app.database.session import get_db
from app.models import User
from app.repositories import user_repository
from app.schemas.auth import GuestCreateRequest, GuestLogoutOut
from app.schemas.profile import GuestSessionOut, UserOut
from app.services import profile_service

router = APIRouter(prefix="/auth", tags=["auth"])


@router.post("/guest", response_model=GuestSessionOut, status_code=status.HTTP_201_CREATED)
def create_guest_session(payload: GuestCreateRequest | None = None, db: Session = Depends(get_db)):
    """Create an anonymous guest. The returned token is shown once — store it securely."""

    settings = get_settings()
    payload = payload or GuestCreateRequest()
    user, token = user_repository.create_guest(db, display_name=payload.display_name)

    seed_demo = payload.seed_demo
    if seed_demo is None:
        seed_demo = settings.demo_mode
    demo_seeded = False
    if seed_demo:
        demo_seeded = seed_demo_wardrobe(db, user)
        db.refresh(user)

    profile = user.profile
    preferences = user.preferences
    changed = False
    if payload.display_name:
        profile.display_name = payload.display_name
        changed = True
    if payload.age_group:
        profile.age_group = payload.age_group
        changed = True
    if payload.location_name:
        profile.location_name = payload.location_name
        changed = True
    if payload.latitude is not None:
        profile.latitude = payload.latitude
        changed = True
    if payload.longitude is not None:
        profile.longitude = payload.longitude
        changed = True
    if payload.styles:
        preferences.styles = payload.styles
        changed = True
    if payload.favorite_colors:
        preferences.favorite_colors = payload.favorite_colors
        changed = True
    if changed:
        db.add_all([profile, preferences])
        db.commit()
        db.refresh(user)

    return {
        "user_id": user.id,
        "guest_token": token,
        "is_guest": user.is_guest,
        "demo_seeded": demo_seeded,
        "profile": profile_service.profile_out(profile, preferences, user.measurements, settings),
        "disclaimer": DISCLAIMER,
    }


@router.get("/me", response_model=UserOut)
def whoami(user: User = Depends(get_current_user)):
    return profile_service.user_out(user, get_settings())


@router.delete("/me", response_model=GuestLogoutOut)
def delete_guest_account(user: User = Depends(get_current_user), db: Session = Depends(get_db)):
    """Delete the guest profile and all associated private photos."""

    storage = get_storage()
    for prefix in (f"person/{user.id}", f"wardrobe/{user.id}", f"avatars/{user.id}", f"outfits/{user.id}", f"tryon/{user.id}"):
        storage.delete_prefix(prefix)
    db.delete(user)
    db.commit()
    return {"message": "Guest profile and private media deleted."}


@router.post("/logout", response_model=GuestLogoutOut)
def logout():
    """Guest sessions are device-held tokens; deleting the token locally logs out."""

    return {"message": "Guest token discarded. Create a new guest session to start again."}
