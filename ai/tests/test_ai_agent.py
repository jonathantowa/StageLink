from fastapi.testclient import TestClient

from main import app


def test_ai_agent_page():
    response = TestClient(app).get("/ai-agent")
    assert response.status_code == 200
    assert "AI 에이전트" in response.text
