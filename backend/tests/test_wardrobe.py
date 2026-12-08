from __future__ import annotations

from tests.helpers import add_item


def test_wardrobe_crud_flow(client, guest):
    item = add_item(
        client,
        guest["headers"],
        "Soft Pink Blouse",
        "tops",
        color_name="soft pink",
        color_hex="#FFDDE5",
        style_tags=["romantic", "elegant"],
        formality=3,
        notes="Worn to a spring brunch",
    )
    assert item["source_type"] == "real"
    assert item["is_owned"] is True
    assert item["category_name"] == "Tops"

    listing = client.get("/api/v1/wardrobe", headers=guest["headers"]).json()
    assert listing["total"] == 1
    assert listing["summary"]["owned"] == 1

    search = client.get("/api/v1/wardrobe", headers=guest["headers"], params={"search": "pink"})
    assert search.json()["total"] == 1

    filter_response = client.get(
        "/api/v1/wardrobe", headers=guest["headers"], params={"category": "dresses"}
    )
    assert filter_response.json()["total"] == 0

    updated = client.put(
        f"/api/v1/wardrobe/items/{item['id']}",
        headers=guest["headers"],
        json={"name": "Blush Silk Blouse", "formality": 4},
    )
    assert updated.status_code == 200
    assert updated.json()["name"] == "Blush Silk Blouse"
    assert updated.json()["formality"] == 4

    deleted = client.delete(f"/api/v1/wardrobe/items/{item['id']}", headers=guest["headers"])
    assert deleted.status_code == 200
    assert client.get(f"/api/v1/wardrobe/items/{item['id']}", headers=guest["headers"]).status_code == 404


def test_wardrobe_validation(client, guest):
    response = client.post(
        "/api/v1/wardrobe/items",
        headers=guest["headers"],
        json={"name": "Mystery", "category_slug": "hats"},
    )
    assert response.status_code == 422
    assert response.json()["error"]["code"] == "VALIDATION_ERROR"


def test_wardrobe_ownership(client, guest, other_guest):
    item = add_item(client, guest["headers"], "Private Coat", "outerwear")
    assert client.get(f"/api/v1/wardrobe/items/{item['id']}", headers=other_guest["headers"]).status_code == 404
    assert (
        client.put(
            f"/api/v1/wardrobe/items/{item['id']}",
            headers=other_guest["headers"],
            json={"name": "Stolen"},
        ).status_code
        == 404
    )
    assert client.delete(f"/api/v1/wardrobe/items/{item['id']}", headers=other_guest["headers"]).status_code == 404


def test_cannot_reference_foreign_image(client, guest, other_guest):
    response = client.post(
        "/api/v1/wardrobe/items",
        headers=guest["headers"],
        json={
            "name": "Injected",
            "category_slug": "tops",
            "image_path": f"wardrobe/{other_guest['user_id']}/sneaky.png",
        },
    )
    assert response.status_code == 422
    assert "uploaded through the app" in response.json()["error"]["message"]
