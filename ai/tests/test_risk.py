from fastapi.testclient import TestClient

from main import app


def test_risk_page():
    response = TestClient(app).get("/risk")
    assert response.status_code == 200
    assert "이상 거래 분석" in response.text
