from __future__ import annotations

from tests.helpers import build_wardrobe, generate_outfits, make_image, upload_person


def _prepare(client, guest):
    build_wardrobe(client, guest["headers"])
    body = generate_outfits(client, guest["headers"], occasion="work", count=5)
    outfit = body["recommendations"][0]["outfit"]
    person = upload_person(client, guest["headers"])
    return outfit, person


def test_tryon_creates_async_session_with_result(client, guest):
    outfit, person = _prepare(client, guest)
    response = client.post(
        "/api/v1/tryon/sessions",
        headers=guest["headers"],
        json={"outfit_id": outfit["id"], "person_image_path": person["path"], "consent": True},
    )
    assert response.status_code == 201, response.text
    session = response.json()
    assert session["status"] in {"queued", "processing", "completed"}
    assert session["quality"]["passed"] is True
    assert session["outfit"]["id"] == outfit["id"]
    assert session["garment_items"]

    status = client.get(f"/api/v1/tryon/sessions/{session['id']}", headers=guest["headers"])
    assert status.status_code == 200
    completed = status.json()
    assert completed["status"] == "completed", completed
    assert completed["results"]
    result = completed["results"][0]
    assert result["image_url"]

    image = client.get(result["image_url"])
    assert image.status_code == 200
    assert image.headers["content-type"] == "image/jpeg"

    saved = client.patch(
        f"/api/v1/tryon/results/{result['id']}",
        headers=guest["headers"],
        json={"is_saved": True},
    )
    assert saved.status_code == 200
    collections = client.get("/api/v1/collections", headers=guest["headers"]).json()
    assert collections["counts"]["tryon_results"] == 1

    deleted = client.delete(f"/api/v1/tryon/results/{result['id']}", headers=guest["headers"])
    assert deleted.status_code == 200
    assert client.get(result["image_url"]).status_code == 404


def test_tryon_quality_gate_rejects_flat_photo(client, guest):
    outfit, _ = _prepare(client, guest)
    flat = client.post(
        "/api/v1/uploads",
        headers=guest["headers"],
        params={"purpose": "person"},
        files={"file": ("flat.png", make_image(with_shape=False), "image/png")},
    )
    assert flat.status_code == 201
    response = client.post(
        "/api/v1/tryon/sessions",
        headers=guest["headers"],
        json={"outfit_id": outfit["id"], "person_image_path": flat.json()["path"], "consent": True},
    )
    assert response.status_code == 201
    body = response.json()
    assert body["status"] == "failed"
    assert body["quality"]["passed"] is False
    assert "quality check" in body["error_message"].lower()
    assert body["results"] == []


def test_tryon_requires_consent_and_owned_photo(client, guest, other_guest):
    outfit, person = _prepare(client, guest)
    without_consent = client.post(
        "/api/v1/tryon/sessions",
        headers=guest["headers"],
        json={"outfit_id": outfit["id"], "person_image_path": person["path"], "consent": False},
    )
    assert without_consent.status_code == 422

    foreign_photo = client.post(
        "/api/v1/tryon/sessions",
        headers=other_guest["headers"],
        json={"outfit_id": outfit["id"], "person_image_path": person["path"], "consent": True},
    )
    assert foreign_photo.status_code == 404


def test_tryon_session_ownership_and_delete(client, guest, other_guest):
    outfit, person = _prepare(client, guest)
    response = client.post(
        "/api/v1/tryon/sessions",
        headers=guest["headers"],
        json={"outfit_id": outfit["id"], "person_image_path": person["path"], "consent": True},
    )
    session_id = response.json()["id"]

    assert client.get(f"/api/v1/tryon/sessions/{session_id}", headers=other_guest["headers"]).status_code == 404
    assert client.delete(f"/api/v1/tryon/sessions/{session_id}", headers=other_guest["headers"]).status_code == 404

    details = client.get(f"/api/v1/tryon/sessions/{session_id}", headers=guest["headers"]).json()
    result_url = details["results"][0]["image_url"]
    assert client.delete(f"/api/v1/tryon/sessions/{session_id}", headers=guest["headers"]).status_code == 200
    assert client.get(f"/api/v1/tryon/sessions/{session_id}", headers=guest["headers"]).status_code == 404
    assert client.get(result_url).status_code == 404


def test_tryon_item_selection(client, guest):
    build_wardrobe(client, guest["headers"])
    wardrobe = client.get("/api/v1/wardrobe", headers=guest["headers"]).json()["items"]
    top = next(item for item in wardrobe if item["category_slug"] == "tops")
    bottom = next(item for item in wardrobe if item["category_slug"] == "bottoms")
    person = upload_person(client, guest["headers"])

    response = client.post(
        "/api/v1/tryon/sessions",
        headers=guest["headers"],
        json={
            "item_ids": [top["id"], bottom["id"]],
            "person_image_path": person["path"],
            "consent": True,
        },
    )
    assert response.status_code == 201, response.text
    body = response.json()
    assert body["status"] in {"queued", "processing", "completed"}
    assert len(body["garment_items"]) == 2
