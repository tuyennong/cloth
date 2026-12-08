"""Token hashing and signed media URL helpers.

The prototype uses Guest Mode: the client receives a random opaque token once
and stores it on the device.  Only a keyed hash of that token is persisted, so
a database leak does not expose usable tokens.
"""

from __future__ import annotations

import base64
import hashlib
import hmac
import secrets
import time
from urllib.parse import quote

from app.core.config import Settings


def new_guest_token() -> str:
    return f"guest_{secrets.token_urlsafe(32)}"


def hash_token(token: str, secret: str) -> str:
    return hmac.new(secret.encode("utf-8"), token.encode("utf-8"), hashlib.sha256).hexdigest()


def mask_token(token: str) -> str:
    return f"{token[:10]}…{token[-4:]}" if len(token) > 16 else "guest_…"


def _b64encode(data: bytes) -> str:
    return base64.urlsafe_b64encode(data).decode("ascii").rstrip("=")


def sign_media_path(path: str, expires_at: int, settings: Settings) -> str:
    message = f"{path}:{expires_at}".encode("utf-8")
    signature = hmac.new(settings.media_signing_secret.encode("utf-8"), message, hashlib.sha256).digest()
    return _b64encode(signature)


def build_media_url(path: str | None, settings: Settings, ttl_seconds: int | None = None) -> str | None:
    """Return a time-limited relative URL for a stored media path."""

    if not path:
        return None
    ttl = ttl_seconds if ttl_seconds is not None else settings.media_url_ttl_seconds
    expires_at = int(time.time()) + ttl
    signature = sign_media_path(path, expires_at, settings)
    return f"{settings.api_v1_prefix}/media/{quote(path)}?exp={expires_at}&sig={signature}"


def verify_media_signature(path: str, expires_at: int, signature: str, settings: Settings) -> bool:
    if expires_at < int(time.time()):
        return False
    expected = sign_media_path(path, expires_at, settings)
    return hmac.compare_digest(expected, signature)
