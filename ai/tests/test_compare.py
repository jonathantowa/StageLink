from fastapi.testclient import TestClient

from main import app


def test_compare_page():
    response = TestClient(app).get("/compare")
    assert response.status_code == 200
    assert "취소·양도 금액 비교" in response.text
