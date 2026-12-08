"""Test configuration.

Environment variables are set before importing the application so the test
suite never touches the development database or storage folders.
"""

from __future__ import annotations

import os
import tempfile
from pathlib import Path

import pytest

TEST_ROOT = Path(tempfile.mkdtemp(prefix="aifs-tests-"))
os.environ["DATABASE_URL"] = f"sqlite:///{(TEST_ROOT / 'test.db').as_posix()}"
os.environ["STORAGE_DIR"] = str(TEST_ROOT / "storage")
os.environ["DATA_DIR"] = str(TEST_ROOT)
os.environ["MOCK_TRYON_DELAY_SECONDS"] = "0"
os.environ["DEMO_MODE"] = "false"
os.environ["WEATHER_PROVIDER"] = "mock"
os.environ["TRYON_PROVIDER"] = "mock"
os.environ["LLM_PROVIDER"] = "template"
os.environ["GUEST_TOKEN_SECRET"] = "test-guest-secret"
os.environ["MEDIA_SIGNING_SECRET"] = "test-media-secret"
os.environ["WEATHER_CACHE_MINUTES"] = "1"


@pytest.fixture(scope="session")
def client():
    from fastapi.testclient import TestClient

    from app.main import app

    with TestClient(app) as test_client:
        yield test_client


@pytest.fixture()
def guest(client: TestClient) -> dict:
    response = client.post("/api/v1/auth/guest", json={"seed_demo": False})
    assert response.status_code == 201, response.text
    body = response.json()
    return {
        "token": body["guest_token"],
        "user_id": body["user_id"],
        "headers": {"X-Guest-Token": body["guest_token"]},
        "profile": body["profile"],
    }


@pytest.fixture()
def other_guest(client: TestClient) -> dict:
    response = client.post("/api/v1/auth/guest", json={"seed_demo": False})
    assert response.status_code == 201
    body = response.json()
    return {"token": body["guest_token"], "user_id": body["user_id"], "headers": {"X-Guest-Token": body["guest_token"]}}
