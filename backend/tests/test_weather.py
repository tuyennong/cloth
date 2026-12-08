from __future__ import annotations


def test_current_weather_mock_fallback(client, guest):
    response = client.get(
        "/api/v1/weather/current",
        headers=guest["headers"],
        params={"location": "Ho Chi Minh City"},
    )
    assert response.status_code == 200
    body = response.json()
    assert body["source"] in {"mock", "mock-fallback", "openweather"}
    assert -30 <= body["temperature_c"] <= 50
    assert body["summary"]
    assert len(body["hourly"]) >= 12
    assert len(body["daily"]) >= 3
    assert body["season"] in {"spring", "summer", "autumn", "winter"}


def test_planned_time_uses_forecast_hour(client, guest):
    response = client.get(
        "/api/v1/weather/forecast",
        headers=guest["headers"],
        params={"location": "Da Lat", "planned_time": "2026-12-24T19:00:00"},
    )
    assert response.status_code == 200
    body = response.json()
    assert body["planned_time"].startswith("2026-12-24T19:00")


def test_metadata_weather_uses_profile_location(client, guest):
    client.put(
        "/api/v1/profile",
        headers=guest["headers"],
        json={"location_name": "Hanoi", "latitude": 21.0278, "longitude": 105.8342},
    )
    body = client.get("/api/v1/weather/current", headers=guest["headers"]).json()
    assert body["location_name"] == "Hanoi"
