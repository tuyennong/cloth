"""Application exceptions with machine-readable error codes."""

from __future__ import annotations

from fastapi import HTTPException, status


class AppError(HTTPException):
    def __init__(self, status_code: int, code: str, message: str, details: dict | None = None) -> None:
        super().__init__(
            status_code=status_code,
            detail={"code": code, "message": message, "details": details or {}},
        )


class NotFoundError(AppError):
    def __init__(self, message: str = "Resource not found", details: dict | None = None) -> None:
        super().__init__(status.HTTP_404_NOT_FOUND, "NOT_FOUND", message, details)


class PermissionDeniedError(AppError):
    def __init__(self, message: str = "You do not have access to this resource") -> None:
        super().__init__(status.HTTP_403_FORBIDDEN, "PERMISSION_DENIED", message)


class ValidationAppError(AppError):
    def __init__(self, message: str, details: dict | None = None) -> None:
        super().__init__(422, "VALIDATION_ERROR", message, details)


class UsageLimitError(AppError):
    def __init__(self, message: str = "Daily try-on limit reached. Try again tomorrow.", details: dict | None = None) -> None:
        super().__init__(status.HTTP_429_TOO_MANY_REQUESTS, "USAGE_LIMIT_REACHED", message, details)


class ProviderError(AppError):
    def __init__(self, message: str = "The AI provider is unavailable right now", details: dict | None = None) -> None:
        super().__init__(status.HTTP_502_BAD_GATEWAY, "AI_PROVIDER_ERROR", message, details)
