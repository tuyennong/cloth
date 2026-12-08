from __future__ import annotations

from tests.helpers import make_image, upload_person


def test_upload_person_and_signed_media(client, guest):
    image = upload_person(client, guest["headers"])
    assert image["path"].startswith(f"person/{guest['user_id']}/")
    assert image["width"] == 800 and image["height"] == 1000

    url = image["image_url"]
    response = client.get(url)
    assert response.status_code == 200
    assert response.headers["content-type"] in {"image/png", "image/jpeg"}

    tampered = client.get(url.replace("sig=", "sig=bad"))
    assert tampered.status_code == 403
    assert tampered.json()["error"]["code"] == "MEDIA_FORBIDDEN"


def test_upload_rejects_non_image_and_small_images(client, guest):
    response = client.post(
        "/api/v1/uploads",
        headers=guest["headers"],
        params={"purpose": "wardrobe"},
        files={"file": ("fake.png", b"definitely-not-an-image", "image/png")},
    )
    assert response.status_code == 422
    assert response.json()["error"]["code"] == "IMAGE_INVALID"

    response = client.post(
        "/api/v1/uploads",
        headers=guest["headers"],
        params={"purpose": "person"},
        files={"file": ("small.png", make_image(width=120, height=120), "image/png")},
    )
    assert response.status_code == 422
    assert "too small" in response.json()["error"]["message"].lower()


def test_upload_ownership_on_delete(client, guest, other_guest):
    image = upload_person(client, guest["headers"])
    denied = client.delete(
        "/api/v1/uploads", headers=other_guest["headers"], params={"path": image["path"]}
    )
    assert denied.status_code == 403

    allowed = client.delete("/api/v1/uploads", headers=guest["headers"], params={"path": image["path"]})
    assert allowed.status_code == 200
    assert client.get(image["image_url"]).status_code == 404
