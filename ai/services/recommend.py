from typing import Literal
from datetime import datetime, timezone, timedelta
import re

import httpx
from settings import settings

from llm.ollama import chat
from pydantic import BaseModel, Field


class Show(BaseModel):
    id: str = Field(max_length=18)
    title: str = Field(max_length=300)
    category: str = Field(max_length=100)
    venue: str = Field(max_length=300)
    poster: str
    price: int | None
    period: str
    region_code: str = Field(default="", exclude=True)
    address: str = Field(default="", exclude=True)
    description: str = Field(default="", exclude=True)


class Preference(BaseModel):
    genre: str = Field(max_length=100)
    query: str = Field(max_length=80)


async def available_shows():
    async with httpx.AsyncClient(timeout=8, trust_env=False) as client:
        response = await client.get(settings.spring_base_url.rstrip("/") + "/api/performances")
        response.raise_for_status()
    now = datetime.now(timezone.utc)
    shows = []
    korea = timezone(timedelta(hours=9))
    for row in response.json():
        if row["title"].startswith("StageLink 샘플"):
            continue
        sessions = [s for s in row["sessions"] if s["status"] == "OPEN"
                    and s.get("bookingOpensAt") and s.get("bookingClosesAt")
                    and datetime.fromisoformat(s["bookingOpensAt"]) <= now
                    < datetime.fromisoformat(s["bookingClosesAt"])]
        if not sessions:
            continue
        dates = sorted({datetime.fromisoformat(s["startsAt"]).astimezone(korea).strftime("%y.%m.%d")
                        for s in sessions})
        shows.append(Show(id=str(row["performanceId"]), title=row["title"],
                          category=row["categoryName"], venue=row["venue"]["venueName"],
                          region_code=row["venue"].get("regionCode") or "",
                          address=row["venue"].get("address") or "",
                          description=row.get("description") or "",
                          poster=row.get("posterPath") or "",
                          price=min((s["minBaseAmount"] for s in sessions if s.get("minBaseAmount") is not None), default=None),
                          period=dates[0] if len(dates) == 1 else dates[0] + " – " + dates[-1]))
    return shows


SUGGESTIONS = {
    "가족과 함께": "아동·가족", "잔잔한 클래식": "클래식·무용", "친구와 볼 뮤지컬": "뮤지컬",
    "신나는 콘서트": "콘서트", "데이트 전시": "전시", "친구와 볼 연극": "연극", "축제 나들이": "축제·레저"
}


def recommend(data: Preference, items: list[Show]):
    query = data.query.strip().casefold()
    words = {re.sub(r"(에서|으로|이랑|과|와|을|를|에)$", "", w) for w in query.split()}
    words = {w for w in words if len(w) >= 2}
    genre = data.genre or SUGGESTIONS.get(query)
    if not genre:
        genre = next((name for name in SUGGESTIONS.values()
                      if any(part in query for part in name.split("·"))), None)
    if not genre and any(w in query for w in ("아이", "어린이", "자녀")):
        genre = "아동·가족"
    matches = []
    for item in items:
        if genre and item.category != genre:
            continue
        text = f"{item.title} {item.venue} {item.category}".casefold()
        score = sum(word in text for word in words)
        if score or genre or not query:
            matches.append((score, item))
    return [item for _, item in sorted(matches, key=lambda row: -row[0])[:16]]


class Intent(BaseModel):
    genre: Literal["", "뮤지컬", "콘서트", "클래식·무용", "아동·가족", "연극", "전시", "축제·레저"]
    region: str = Field(max_length=30)
    mood: str = Field(max_length=30)
    audience: str = Field(max_length=30)
    keywords: list[str] = Field(max_length=5)


async def analyze(query: str) -> Intent:
    reply = await chat([
        {"role": "system", "content": (
            "한국 공연 검색 문장을 분석한다. 명시한 장르는 genre, 명시한 지역만 region(서울, 부산 등 조사 제외), "
            "분위기는 mood, 동행자는 audience, 작품명·가수·소재 핵심어는 keywords에 넣는다. "
            "언급이 없는 값은 빈 문자열 또는 빈 배열. 장르가 없으면 genre는 빈 문자열. "
            "예: 가족과 함께 → audience 가족. 잔잔한 클래식 → genre 클래식·무용, mood 잔잔한. "
            "서울에서 친구와 볼 뮤지컬 → region 서울, audience 친구, genre 뮤지컬."
        )},
        {"role": "user", "content": query},
    ], schema=Intent.model_json_schema())
    intent = Intent.model_validate_json(reply)
    if not any((intent.genre, intent.region, intent.mood, intent.audience, intent.keywords)):
        raise ValueError("분석 조건 없음")
    # 소형 모델이 명시한 장르를 keywords에만 담는 경우를 보완한다.
    if not intent.genre:
        intent.genre = next((genre for genre in SUGGESTIONS.values()
                             if any(part in query for part in genre.split("·"))), "")
    return intent


def match_intent(data: Preference, intent: Intent, items: list[Show]):
    genre = data.genre or intent.genre
    region = re.sub(r"(특별시|광역시|시|도)$", "", intent.region.strip())
    codes = {"서울": "SEOUL", "부산": "BUSAN", "경기": "GYEONGGI", "대전": "DAEJEON",
             "인천": "INCHEON", "대구": "DAEGU", "광주": "GWANGJU", "제주": "JEJU"}
    mood_genres = {
        "잔잔|차분|편안|힐링|조용": ("클래식·무용", "전시"),
        "신나|신나는|활기|열정|에너지": ("콘서트", "축제·레저"),
        "로맨|감성|낭만": ("뮤지컬", "연극"),
    }
    audience_genres = {
        "가족|아이|어린|자녀|유아": ("아동·가족",),
        "연인|커플|데이트": ("전시", "뮤지컬"),
        "친구": ("콘서트", "연극", "축제·레저"),
    }
    scores = []
    for show in items:
        if genre and show.category != genre:
            continue
        if region in codes and show.region_code:
            if show.region_code != codes[region]:
                continue
        elif region and region not in (show.address or show.venue + " " + show.title):
            continue
        text = f"{show.title} {show.category} {show.venue} {show.description}".casefold()
        score = sum(10 for word in intent.keywords if word.strip() and word.casefold() in text)
        for value, groups in ((intent.mood, mood_genres), (intent.audience, audience_genres)):
            if value and value.casefold() in text:
                score += 3
            if any(re.search(pattern, value) and show.category in genres for pattern, genres in groups.items()):
                score += 5
        if score or genre or region:
            scores.append((score, show))
    return [show for _, show in sorted(scores, key=lambda pair: -pair[0])]
