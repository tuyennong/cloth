"""Profile serialization shared by auth and profile endpoints."""

from __future__ import annotations

from app.core.config import Settings
from app.models import BodyMeasurements, FashionPreferences, User, UserProfile
from app.services.serializers import media_url


def measurements_out(measurements: BodyMeasurements | None) -> dict | None:
    if measurements is None:
        return None
    return {
        "height_cm": measurements.height_cm,
        "weight_kg": measurements.weight_kg,
        "chest_cm": measurements.chest_cm,
        "waist_cm": measurements.waist_cm,
        "hips_cm": measurements.hips_cm,
        "inseam_cm": measurements.inseam_cm,
        "shoe_size": measurements.shoe_size,
        "preferred_fit": measurements.preferred_fit,
        "notes": measurements.notes,
        "updated_at": measurements.updated_at,
    }


def preferences_out(preferences: FashionPreferences | None) -> dict:
    preferences = preferences
    return {
        "styles": list(preferences.styles or []) if preferences else [],
        "favorite_colors": list(preferences.favorite_colors or []) if preferences else [],
        "avoid_colors": list(preferences.avoid_colors or []) if preferences else [],
        "preferred_formality": preferences.preferred_formality if preferences else 3,
        "comfort_priority": preferences.comfort_priority if preferences else 3,
        "include_catalog": preferences.include_catalog if preferences else False,
    }


def profile_out(
    profile: UserProfile,
    preferences: FashionPreferences | None,
    measurements: BodyMeasurements | None,
    settings: Settings,
) -> dict:
    return {
        "id": profile.id,
        "display_name": profile.display_name,
        "age_group": profile.age_group,
        "avatar_url": media_url(profile.avatar_path, settings),
        "avatar_path": profile.avatar_path,
        "location_name": profile.location_name,
        "latitude": profile.latitude,
        "longitude": profile.longitude,
        "guardian_consent": profile.guardian_consent,
        "onboarding_completed": profile.onboarding_completed,
        "measurements": measurements_out(measurements),
        "preferences": preferences_out(preferences),
        "created_at": profile.created_at,
        "updated_at": profile.updated_at,
    }


def user_out(user: User, settings: Settings) -> dict:
    return {
        "id": user.id,
        "is_guest": user.is_guest,
        "created_at": user.created_at,
        "profile": profile_out(user.profile, user.preferences, user.measurements, settings),
    }
