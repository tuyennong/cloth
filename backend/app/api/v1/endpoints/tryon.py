"""Photo-based virtual try-on endpoints with async job handling."""

from __future__ import annotations

from fastapi import APIRouter, BackgroundTasks, Depends, Query, status
from sqlalchemy.orm import Session

from app.api.v1.deps import get_current_user
from app.core.config import get_settings
from app.core.errors import NotFoundError
from app.database.session import get_db
from app.models import User
from app.repositories import tryon_repository
from app.schemas.common import ApiMessage
from app.schemas.tryon import TryOnCreateRequest, TryOnResultSaveRequest, TryOnSessionListOut, TryOnSessionOut
from app.services import tryon_service

router = APIRouter(prefix="/tryon", tags=["try-on"])


@router.post("/sessions", response_model=TryOnSessionOut, status_code=status.HTTP_201_CREATED)
def create_session(
    payload: TryOnCreateRequest,
    background_tasks: BackgroundTasks,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    session = tryon_service.create_session(db, user, payload)
    if session.status == "queued":
        background_tasks.add_task(tryon_service.run_session, session.id)
    return tryon_service.serialize_session(session, db, user.id, get_settings())


@router.get("/sessions", response_model=TryOnSessionListOut)
def list_sessions(
    limit: int = Query(default=20, ge=1, le=50),
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    sessions = tryon_repository.list_sessions(db, user.id, limit=limit)
    settings = get_settings()
    return {
        "sessions": [
            tryon_service.serialize_session(session, db, user.id, settings) for session in sessions
        ],
        "total": len(sessions),
    }


@router.get("/sessions/{session_id}", response_model=TryOnSessionOut)
def get_session(
    session_id: str,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    session = tryon_service.get_session_or_404(db, user.id, session_id)
    return tryon_service.serialize_session(session, db, user.id, get_settings())


@router.delete("/sessions/{session_id}", response_model=ApiMessage)
def delete_session(
    session_id: str,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    tryon_service.delete_session(db, user.id, session_id)
    return {"message": "Try-on session and its generated previews were deleted."}


@router.patch("/results/{result_id}", response_model=ApiMessage)
def save_result(
    result_id: str,
    payload: TryOnResultSaveRequest,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    result = tryon_repository.get_result(db, user.id, result_id)
    if result is None or result.deleted_at is not None:
        raise NotFoundError("Try-on result not found")
    result.is_saved = payload.is_saved
    db.add(result)
    db.commit()
    return {"message": "Try-on result saved." if payload.is_saved else "Try-on result removed from saved items."}


@router.delete("/results/{result_id}", response_model=ApiMessage)
def delete_result(
    result_id: str,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    tryon_service.delete_result(db, user.id, result_id)
    return {"message": "Try-on result deleted."}
