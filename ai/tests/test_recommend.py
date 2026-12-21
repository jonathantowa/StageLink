from fastapi.testclient import TestClient

from main import app


def test_recommend_page():
    response = TestClient(app).get("/recommend")
    assert response.status_code == 200
    assert "맞춤 공연 추천" in response.text
