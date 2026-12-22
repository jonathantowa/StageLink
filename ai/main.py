import asyncio

import httpx
import uvicorn

from fastapi import FastAPI, HTTPException, Request
from fastapi.staticfiles import StaticFiles
from fastapi.templating import Jinja2Templates
from pydantic import BaseModel, Field

from llm.ai_agent import answer, lookup
from llm.knowledge import find_answer

from services.recommend import (
    Preference,
    available_shows,
    recommend,
    analyze,
    match_intent,
    SUGGESTIONS
)

from settings import ROOT, settings


app = FastAPI(title=settings.app_name)

web = ROOT / "web"

app.mount(
    "/static",
    StaticFiles(directory=web / "static"),
    name="static"
)

fonts = ROOT.parent / "front" / "public" / "fonts"

if fonts.is_dir():
    app.mount(
        "/fonts",
        StaticFiles(directory=fonts),
        name="fonts"
    )

templates = Jinja2Templates(
    directory=web / "templates"
)

# 로컬 LLM의 동시 요청에 따른 자원 과부하 방지
busy = asyncio.Lock()


class Question(BaseModel):
    question: str = Field(min_length=1, max_length=400)
    context: str = Field(default="", max_length=140)


# AI 상담 화면에서 공연 추천 기능을 호출하는 도구
async def recommend_tool(question: str):

    # Spring Boot API에서 실제 예매 가능 공연을 조회한다.
    items = await available_shows()

    # 자연어 질문에서 장르, 지역, 분위기, 동행자를 분석한다.
    intent = await analyze(question)

    preference = Preference(
        genre="",
        query=question[:80]
    )

    # 실제 공연 데이터와 사용자 조건을 비교한다.
    matches = match_intent(
        preference,
        intent,
        items
    )[:3]

    if not matches:
        return {
            "answer": "현재 조건에 맞는 예매 가능 공연이 없습니다. "
                      "지역이나 장르를 변경해 주세요."
        }

    replies = []
    links = []

    for show in matches:

        price = (
            f"{show.price:,}원부터"
            if show.price is not None
            else "가격 확인 필요"
        )

        replies.append(
            f"{show.title}\n"
            f"장르: {show.category}\n"
            f"장소: {show.venue}\n"
            f"일정: {show.period}\n"
            f"가격: {price}"
        )

        links.append({
            "title": show.title,
            "id": show.id,
            "session": None
        })

    # LLM이 공연명을 임의로 생성하지 않도록 조회 결과를 직접 반환한다.
    return {
        "answer": "\n\n".join(replies),
        "shows": links,
        "base": settings.spring_base_url
    }


# AI 상담 및 기능별 도구 호출
@app.post("/api/ai-agent")
async def ask(data: Question):

    question = data.question.strip()

    if not question:
        raise HTTPException(
            422,
            "질문을 입력해 주세요."
        )

    # 1. 확정된 서비스 정책은 LLM을 호출하지 않고 답변한다.
    known = find_answer(question)

    if known:
        return {"answer": known}

    # 2. 단순 인사 및 감사 표현 처리
    normalized = "".join(question.split()).strip("!?.,~")

    if normalized in (
            "안녕",
            "안녕하세요",
            "반가워",
            "반갑습니다"
    ):
        return {
            "answer": "안녕하세요! StageLink입니다. "
                      "공연 검색, 예매, 양도, 환불에 대해 문의해 주세요."
        }

    if normalized in (
            "고마워",
            "고마워요",
            "감사합니다",
            "감사해요"
    ):
        return {
            "answer": "감사합니다. "
                      "다른 궁금한 사항이 있으면 언제든 문의해 주세요."
        }

    if busy.locked():
        raise HTTPException(
            429,
            "이전 답변을 생성 중입니다. 잠시 후 다시 시도해 주세요."
        )

    async with busy:

        try:

            # 3. 공연 추천 도구 호출
            if (
                    "추천" in question
                    and not any(
                word in question
                for word in (
                        "취소",
                        "환불",
                        "양도"
                )
            )
            ):
                return await recommend_tool(question)

            # 4. 실시간 공연 조회 도구 호출
            info = await lookup(
                question,
                data.context
            )

            if info is not None:
                return info

            # 5. 서비스 정책 기반 일반 상담
            result = await answer(
                question,
                data.context
            )

        except httpx.TimeoutException:

            raise HTTPException(
                504,
                "응답 시간이 길어지고 있습니다. "
                "다시 시도해 주세요."
            )

        except (
                httpx.HTTPError,
                KeyError,
                TypeError,
                ValueError
        ):

            raise HTTPException(
                503,
                "AI 모델 또는 공연 정보 서버 연결을 확인해 주세요."
            )

    if not result:
        raise HTTPException(
            502,
            "답변을 받지 못했습니다. 다시 시도해 주세요."
        )

    return {"answer": result}


# 맞춤 공연 추천 페이지의 기존 API
@app.post("/api/recommend")
async def suggestions(data: Preference):

    try:

        items = await available_shows()

    except (
            httpx.HTTPError,
            KeyError,
            TypeError,
            ValueError
    ):

        raise HTTPException(
            503,
            "StageLink 공연 목록을 불러오지 못했습니다. "
            "잠시 후 다시 시도해 주세요."
        )

    genres = sorted({
        item.category
        for item in items
    })

    suggestions = [
        {
            "label": label,
            "genre": genre,
            "count": count
        }
        for label, genre in SUGGESTIONS.items()
        if (
               count := sum(
                   item.category == genre
                   for item in items
               )
           ) >= 2
    ]

    result = {
        "genres": genres,
        "base": settings.spring_base_url,
        "suggestions": suggestions
    }

    query = data.query.strip()

    if query:

        try:

            async with asyncio.timeout(25):

                async with busy:
                    intent = await analyze(query)

            matches = match_intent(
                data,
                intent,
                items
            )

            labels = [
                data.genre or intent.genre,
                intent.region,
                intent.mood,
                intent.audience,
                *intent.keywords
            ]

            summary = " · ".join(
                dict.fromkeys(
                    label
                    for label in labels
                    if label
                )
            )

            return {
                **result,
                "items": matches[:settings.recommend_limit],
                "source": "AI 분석 · " + summary
            }

        except (
                TimeoutError,
                httpx.HTTPError,
                KeyError,
                TypeError,
                ValueError
        ):
            pass

    # AI 분석 실패 시 기존 검색어 기반 추천을 사용한다.
    matches = recommend(
        data,
        items
    )

    source = (
        "AI 연결 또는 분석 실패 · 검색어 기준"
        if query
        else "예매 가능 공연"
    )

    return {
        **result,
        "items": matches[:settings.recommend_limit],
        "source": source
    }


# AI 상담 및 공연 추천 화면 제공
@app.get("/")
@app.get("/{page}")
async def screen(
        request: Request,
        page: str = "ai-agent"
):

    page = page.removesuffix(".html")

    if page not in (
            "ai-agent",
            "recommend"
    ):
        raise HTTPException(404)

    return templates.TemplateResponse(
        request=request,
        name=page + ".html"
    )


# FastAPI 서버 실행
if __name__ == "__main__":

    uvicorn.run(
        app,
        host=settings.app_host,
        port=settings.app_port
    )