"""Small shared helpers (time, text, colour)."""

from __future__ import annotations

import re
from datetime import datetime, timezone

_SEASON_BY_MONTH = {
    12: "winter", 1: "winter", 2: "winter",
    3: "spring", 4: "spring", 5: "spring",
    6: "summer", 7: "summer", 8: "summer",
    9: "autumn", 10: "autumn", 11: "autumn",
}


def utcnow() -> datetime:
    """Naive UTC timestamp (SQLite friendly, still unambiguous)."""

    return datetime.now(timezone.utc).replace(tzinfo=None)


def season_for(month: int) -> str:
    return _SEASON_BY_MONTH.get(month, "summer")


def slugify(value: str) -> str:
    value = re.sub(r"[^a-z0-9]+", "-", value.strip().lower())
    return value.strip("-") or "item"


def clamp(value: float, low: float = 0.0, high: float = 1.0) -> float:
    return max(low, min(high, value))


def jaccard(a: set[str], b: set[str]) -> float:
    if not a and not b:
        return 1.0
    union = a | b
    return len(a & b) / len(union) if union else 1.0
