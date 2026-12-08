from __future__ import annotations

from tests.helpers import build_wardrobe, generate_outfits


def test_stylist_returns_diverse_grounded_recommendations(client, guest):
    build_wardrobe(client, guest["headers"])
    client.put(
        "/api/v1/profile/preferences",
        headers=guest["headers"],
        json={
            "styles": ["romantic", "minimal"],
            "favorite_colors": ["soft pink", "cream"],
            "avoid_colors": [],
            "preferred_formality": 3,
            "comfort_priority": 3,
            "include_catalog": False,
        },
    )
    body = generate_outfits(client, guest["headers"], occasion="date", count=6)

    recommendations = body["recommendations"]
    assert 5 <= len(recommendations) <= 6
    assert body["context"]["weather"]["summary"]
    assert body["context"]["wardrobe_items_considered"] == 11

    signatures = set()
    scores = []
    for index, recommendation in enumerate(recommendations, start=1):
        outfit = recommendation["outfit"]
        assert recommendation["rank"] == index
        assert recommendation["explanation"]
        assert len(recommendation["reasons"]) == 5
        assert {reason["factor"] for reason in recommendation["reasons"]} == {
            "weather", "style", "occasion", "personal", "diversity"
        }
        assert outfit["items"]
        assert len({item["item"]["id"] for item in outfit["items"]}) == len(outfit["items"])
        assert outfit["preview_image_url"]
        signatures.add(frozenset(item["item"]["id"] for item in outfit["items"]))
        scores.append(recommendation["score"])

    assert len(signatures) == len(recommendations), "recommendations must not be identical"
    assert scores == sorted(scores, reverse=True)

    # The preview image is accessible through its signed URL.
    preview = client.get(recommendations[0]["outfit"]["preview_image_url"])
    assert preview.status_code == 200
    assert preview.headers["content-type"] == "image/jpeg"


def test_stylist_requires_a_wardrobe(client, guest):
    response = client.post(
        "/api/v1/stylist/generate",
        headers=guest["headers"],
        json={"occasion": "everyday", "count": 5},
    )
    assert response.status_code == 422
    assert response.json()["error"]["code"] == "VALIDATION_ERROR"


def test_unknown_occasion_and_style_are_rejected(client, guest):
    build_wardrobe(client, guest["headers"])
    response = client.post(
        "/api/v1/stylist/generate",
        headers=guest["headers"],
        json={"occasion": "moon_party", "count": 5},
    )
    assert response.status_code == 422

    response = client.post(
        "/api/v1/stylist/generate",
        headers=guest["headers"],
        json={"occasion": "work", "style": "cyberpunk", "count": 5},
    )
    assert response.status_code == 422


def test_replace_item_options_and_commit(client, guest):
    build_wardrobe(client, guest["headers"])
    body = generate_outfits(client, guest["headers"], occasion="work", count=5)
    recommendation = body["recommendations"][0]
    outfit = recommendation["outfit"]
    slot = next((item["slot"] for item in outfit["items"] if item["slot"] in {"top", "dress"}), None)
    assert slot

    response = client.post(
        "/api/v1/stylist/replace-item",
        headers=guest["headers"],
        json={"recommendation_id": recommendation["id"], "slot": slot, "limit": 5},
    )
    assert response.status_code == 200, response.text
    options = response.json()["options"]
    assert options
    assert all(option["reason"] for option in options)
    assert all(option["item"]["id"] != next(item["item"]["id"] for item in outfit["items"] if item["slot"] == slot) for option in options)

    replacement = options[0]["item"]["id"]
    updated = client.post(
        "/api/v1/stylist/replace-item",
        headers=guest["headers"],
        json={
            "recommendation_id": recommendation["id"],
            "slot": slot,
            "limit": 3,
            "replacement_item_id": replacement,
        },
    )
    assert updated.status_code == 200, updated.text
    updated_outfit = updated.json()["updated_outfit"]
    assert slot in {item["slot"] for item in updated_outfit["items"]}
    assert replacement in {item["item"]["id"] for item in updated_outfit["items"]}


def test_save_favorite_and_feedback(client, guest):
    build_wardrobe(client, guest["headers"])
    body = generate_outfits(client, guest["headers"], occasion="everyday", count=5)
    recommendation = body["recommendations"][0]
    outfit_id = recommendation["outfit"]["id"]

    favorite = client.post(
        "/api/v1/collections/favorites",
        headers=guest["headers"],
        json={"kind": "outfit", "outfit_id": outfit_id},
    )
    assert favorite.status_code == 201
    favorite_id = favorite.json()["id"]

    duplicate = client.post(
        "/api/v1/collections/favorites",
        headers=guest["headers"],
        json={"kind": "outfit", "outfit_id": outfit_id},
    )
    assert duplicate.status_code == 201
    assert duplicate.json()["id"] == favorite_id

    collections = client.get("/api/v1/collections", headers=guest["headers"]).json()
    assert collections["counts"]["outfits"] == 1
    assert collections["saved_outfits"][0]["is_saved"] is True

    feedback = client.post(
        f"/api/v1/stylist/recommendations/{recommendation['id']}/feedback",
        headers=guest["headers"],
        json={"feedback": "like"},
    )
    assert feedback.status_code == 200

    removed = client.delete(f"/api/v1/collections/favorites/{favorite_id}", headers=guest["headers"])
    assert removed.status_code == 200
    collections = client.get("/api/v1/collections", headers=guest["headers"]).json()
    assert collections["counts"]["outfits"] == 0
