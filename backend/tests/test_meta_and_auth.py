from __future__ import annotations


def test_health(client):
    response = client.get("/health")
    assert response.status_code == 200
    body = response.json()
    assert body["status"] == "ok"
    assert body["tryon_provider"] in {"mock", "fashn", "replicate"}


def test_meta_has_design_vocabulary(client):
    response = client.get("/api/v1/meta")
    assert response.status_code == 200
    body = response.json()
    assert len(body["age_groups"]) == 7
    assert any(occasion["value"] == "work" for occasion in body["occasions"])
    assert {category["slug"] for category in body["categories"]} >= {
        "tops", "bottoms", "dresses", "outerwear", "shoes", "bags", "accessories"
    }
    assert "simulation" in body["disclaimer"].lower()


def test_requires_guest_token(client):
    assert client.get("/api/v1/profile").status_code == 401
    assert client.get("/api/v1/wardrobe").status_code == 401
    response = client.get("/api/v1/profile", headers={"X-Guest-Token": "guest_not-a-real-token"})
    assert response.status_code == 401
    assert response.json()["error"]["code"] == "INVALID_SESSION"
