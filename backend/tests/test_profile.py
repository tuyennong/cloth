from __future__ import annotations


def test_guest_creates_profile_defaults(client, guest):
    response = client.get("/api/v1/auth/me", headers=guest["headers"])
    assert response.status_code == 200
    body = response.json()
    assert body["is_guest"] is True
    assert body["profile"]["onboarding_completed"] is False
    assert body["profile"]["preferences"]["styles"] == []
    assert body["profile"]["measurements"] is not None


def test_update_profile_and_preferences(client, guest):
    response = client.put(
        "/api/v1/profile",
        headers=guest["headers"],
        json={
            "display_name": "Linh",
            "age_group": "young_adult",
            "location_name": "Da Nang",
            "latitude": 16.0544,
            "longitude": 108.2022,
            "onboarding_completed": True,
        },
    )
    assert response.status_code == 200, response.text
    assert response.json()["display_name"] == "Linh"
    assert response.json()["latitude"] == 16.0544

    response = client.put(
        "/api/v1/profile/preferences",
        headers=guest["headers"],
        json={
            "styles": ["minimal", "romantic"],
            "favorite_colors": ["soft pink", "cream"],
            "avoid_colors": [],
            "preferred_formality": 3,
            "comfort_priority": 4,
            "include_catalog": True,
        },
    )
    assert response.status_code == 200
    assert response.json()["favorite_colors"] == ["soft pink", "cream"]

    response = client.put(
        "/api/v1/profile/measurements",
        headers=guest["headers"],
        json={"height_cm": 165, "waist_cm": 68, "preferred_fit": "relaxed", "shoe_size": 37},
    )
    assert response.status_code == 200
    assert response.json()["preferred_fit"] == "relaxed"


def test_measurement_validation(client, guest):
    response = client.put(
        "/api/v1/profile/measurements",
        headers=guest["headers"],
        json={"height_cm": 20},
    )
    assert response.status_code == 422
    assert response.json()["error"]["code"] == "VALIDATION_ERROR"


def test_delete_guest_removes_account(client, guest):
    response = client.delete("/api/v1/auth/me", headers=guest["headers"])
    assert response.status_code == 200
    follow_up = client.get("/api/v1/auth/me", headers=guest["headers"])
    assert follow_up.status_code == 401
