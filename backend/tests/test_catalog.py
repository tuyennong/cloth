from __future__ import annotations


def test_catalog_seeded_and_searchable(client, guest):
    response = client.get("/api/v1/catalog/search", headers=guest["headers"], params={"q": "blouse"})
    assert response.status_code == 200
    body = response.json()
    assert body["total"] >= 1
    assert any("blouse" in item["title"].lower() for item in body["items"])
    assert body["items"][0]["image_url"]


def test_catalog_filter_by_category_and_color(client, guest):
    response = client.get(
        "/api/v1/catalog/search",
        headers=guest["headers"],
        params={"category": "shoes", "color": "white"},
    )
    assert response.status_code == 200
    body = response.json()
    assert body["total"] >= 1
    assert all(item["category_slug"] == "shoes" for item in body["items"])


def test_save_catalog_item_marks_source_and_is_idempotent(client, guest):
    item = client.get("/api/v1/catalog/search", headers=guest["headers"], params={"q": "trench"}).json()["items"][0]
    first = client.post(f"/api/v1/catalog/items/{item['id']}/save", headers=guest["headers"])
    assert first.status_code == 201
    assert first.json()["source_type"] == "catalog"
    assert first.json()["is_owned"] is False
    second = client.post(f"/api/v1/catalog/items/{item['id']}/save", headers=guest["headers"])
    assert second.status_code == 201
    assert second.json()["id"] == first.json()["id"]

    wardrobe = client.get("/api/v1/wardrobe", headers=guest["headers"], params={"source_type": "catalog"}).json()
    assert wardrobe["total"] == 1
    assert wardrobe["summary"]["catalog"] == 1
    assert wardrobe["summary"]["owned"] == 0
