import asyncio

import httpx
import uvicorn
from fastapi import FastAPI, HTTPException, Request
from fastapi.staticfiles import StaticFiles
from fastapi.templating import Jinja2Templates
from pydantic import BaseModel, Field

from llm.ai_agent import answer
from settings import ROOT, settings

app = FastAPI(title=settings.app_name)
web = ROOT / "web"
app.mount("/static", StaticFiles(directory=web / "static"), name="static")
templates = Jinja2Templates(directory=web / "templates")
busy = asyncio.Lock()


class Question(BaseModel):
    question: str = Field(min_length=1, max_length=400)
    context: str = Field(default="", max_length=140)


@app.post("/api/ai-agent")
async def ask(data: Question):
    question = data.question.strip()
    if not question:
        raise HTTPException(422, "질문을 입력해 주세요.")
    if busy.locked():
        raise HTTPException(429, "이전 답변을 생성 중입니다. 잠시 후 다시 시도해 주세요.")
    async with busy:
        try:
            result = await answer(question, data.context)
        except httpx.TimeoutException:
            raise HTTPException(504, "응답 시간이 길어지고 있습니다. 질문을 짧게 다시 입력해 주세요.")
        except (httpx.HTTPError, KeyError, ValueError):
            raise HTTPException(503, "Ollama 실행 상태와 모델 설치 여부를 확인해 주세요.")
    if not result:
        raise HTTPException(502, "답변을 받지 못했습니다. 다시 시도해 주세요.")
    return {"answer": result}


@app.get("/")
@app.get("/{page}")
async def screen(request: Request, page: str = "ai-agent"):
    if page not in ("ai-agent", "recommend", "compare", "risk"):
        raise HTTPException(404)
    return templates.TemplateResponse(request=request, name=page + ".html")


if __name__ == "__main__":
    uvicorn.run(app, host=settings.app_host, port=settings.app_port)
