import re
from datetime import datetime, timedelta, timezone
from typing import Literal

import httpx
from pydantic import BaseModel, Field

from settings import settings
from llm.ollama import chat
from llm.knowledge import SERVICE_POLICY, find_answer


GUIDE = """
당신은 StageLink 공연 예매 및 공식 티켓 양도 서비스의 AI 상담원입니다.

한국어 존댓말로 정확하고 간결하게 답하세요.
아래 서비스 정책만을 근거로 업무 관련 질문에 답하세요.
확인되지 않은 정책이나 공연 정보를 만들어내지 마세요.
[공연명], [공연장] 등의 예시 문구를 실제 정보처럼 출력하지 마세요.
정보가 부족하면 확인할 수 없다고 안내하세요.
개인정보와 QR 인증정보를 요청하지 마세요.
서비스와 관계없는 질문에는 답변 가능 범위를 안내하세요.

""" + SERVICE_POLICY


KOREA = timezone(timedelta(hours=9))


class Search(BaseModel):
    kind: Literal["guide", "show"]
    title: str = Field(max_length=100)
    genre: str = Field(max_length=30)
    region: str = Field(max_length=30)
    date: str = Field(max_length=10)
    discount: bool
    child: bool


# 서비스 정책 상담 및 일반 질문 처리
async def answer(question: str, context: str = "") -> str:

    known = find_answer(question)

    if known:
        return known

    content = (
        f"앞서 문의한 내용: {context}\n현재 질문: {question}"
        if context else question
    )

    return await chat([
        {"role": "system", "content": GUIDE},
        {"role": "user", "content": content},
    ])


# API의 날짜 및 시간을 한국 표준시로 변환한다.
def local(value):
    return datetime.fromisoformat(value).astimezone(KOREA)


# 공연명 검색을 위한 문자열 정규화
def compact(value):
    return re.sub(r"[^가-힣a-z0-9]", "", value.casefold())


# 명확한 공연 일정 질문은 LLM을 거치지 않고 직접 분류한다.
def classify_schedule(question, now):

    schedule_words = ("오늘", "내일", "모레", "당일")
    show_words = (
        "공연", "콘서트", "뮤지컬",
        "연극", "전시", "클래식", "축제"
    )
    policy_words = (
        "취소", "환불", "양도",
        "수수료", "입장방법", "예매방법"
    )

    if not any(word in question for word in schedule_words):
        return None

    if not any(word in question for word in show_words):
        return None

    if any(word in compact(question) for word in policy_words):
        return None

    # 단순 일정 조회만 직접 분류하고 복합 질문은 LLM에 맡긴다.
    normalized = compact(question)

    simple_queries = {
        compact(day + show + ending)
        for day in schedule_words
        for show in show_words
        for ending in (
            "", "뭐있어", "뭐있나요", "있어", "있나요",
            "알려줘", "알려주세요", "일정",
            "목록", "검색", "보여줘", "보여주세요"
        )
    }

    if normalized not in simple_queries:
        return None

    day = str(now.date())

    for word, offset in (
            ("오늘", 0),
            ("당일", 0),
            ("내일", 1),
            ("모레", 2)
    ):
        if word in question:
            day = str(now.date() + timedelta(days=offset))
            break

    genre = ""

    for name in (
            "콘서트", "뮤지컬", "연극",
            "전시", "클래식", "축제"
    ):
        if name in question:
            genre = name
            break

    return Search(
        kind="show",
        title="",
        genre=genre,
        region="",
        date=day,
        discount=False,
        child=False
    )


# 공연 검색 질문 분석 및 실제 공연 정보 조회
async def lookup(question, context):

    now = datetime.now(KOREA)

    # 명확한 일정 질문은 규칙 기반으로 우선 처리한다.
    search = classify_schedule(question, now)

    # 복합적인 질문은 Ollama의 구조화된 출력으로 분석한다.
    if search is None:

        prompt = (
            f"오늘은 한국 시간 {now.date()}입니다. 질문을 분류하세요. "
            "예매 방법, 개인 예매 내역, 양도, 취소, 환불, 입장 등 "
            "이용 안내는 guide. "
            "공개 공연 검색, 일정, 장소, 가격, 할인 조회는 show. "
            "오늘 공연 뭐 있어?는 반드시 show. "
            "내일 공연 일정 알려줘도 반드시 show. "
            "title은 실제 공연명이나 가수명만 조사 없이 그대로 입력하세요. "
            "공연명이 없으면 빈 문자열을 입력하세요. "
            "genre는 장르, region은 도시명, "
            "date는 요청한 공연 날짜 YYYY-MM-DD. "
            "없는 값은 빈 문자열. "
            "discount는 할인 문의 여부, child는 어린이 동반 여부. "
            "앞 질문은 후속 질문일 때만 참고하세요."
        )

        raw = await chat([
            {"role": "system", "content": prompt},
            {
                "role": "user",
                "content": f"앞 질문: {context}\n현재 질문: {question}"
            },
        ], schema=Search.model_json_schema())

        search = Search.model_validate_json(raw)

    # 일반 정책 질문은 별도의 상담 함수에서 처리한다.
    if search.kind == "guide":
        return None

    day = search.date

    for word, offset in (
            ("오늘", 0),
            ("당일", 0),
            ("내일", 1),
            ("모레", 2)
    ):
        if word in question:
            day = str(now.date() + timedelta(days=offset))
            break

    title = compact(search.title)

    if title in ("공연", "티켓", compact(search.genre)):
        title = ""

    if not any((
            title,
            search.genre,
            search.region,
            day,
            search.child
    )):
        return {
            "answer": "어떤 공연이 궁금하신가요? "
                      "공연명이나 지역, 날짜를 알려주세요."
        }

    base = settings.spring_base_url.rstrip("/")

    # Oracle DB에 직접 접근하지 않고 Spring Boot API를 이용한다.
    async with httpx.AsyncClient(
            base_url=base,
            timeout=8,
            trust_env=False
    ) as client:

        response = await client.get("/api/performances")
        response.raise_for_status()

        matches = []

        for row in response.json():

            if row["title"].startswith("StageLink 샘플"):
                continue

            name = compact(row["title"])

            if (
                    title
                    and title not in name
                    and title not in compact(
                row.get("castDescription") or ""
            )
            ):
                continue

            if (
                    search.genre
                    and search.genre not in row["categoryName"]
            ):
                continue

            venue = row["venue"]

            if search.region and search.region not in " ".join((
                    venue.get("address") or "",
                    venue["venueName"],
                    row["title"]
            )):
                continue

            if (
                    search.child
                    and "가족" not in row["categoryName"]
            ):
                continue

            for session in row["sessions"]:

                start = local(session["startsAt"])

                if start <= now:
                    continue

                if session["status"] in (
                        "CANCELLED",
                        "COMPLETED",
                        "DRAFT"
                ):
                    continue

                if day and str(start.date()) != day:
                    continue

                bookable = (
                        session["status"] == "OPEN"
                        and session.get("bookingOpensAt")
                        and session.get("bookingClosesAt")
                        and local(session["bookingOpensAt"]) <= now
                        < local(session["bookingClosesAt"])
                )

                matches.append((
                    start,
                    row,
                    session,
                    bool(bookable)
                ))

        # 실제 검색 결과가 없는 경우 임의 공연을 생성하지 않는다.
        if not matches:
            return {
                "answer": "해당 조건으로 확인되는 예정 회차가 없습니다. "
                          "공연명이나 지역을 다시 알려주세요."
            }

        replies = []
        links = []
        seen = set()

        # 예매 가능 공연을 우선하고 시작 시간이 빠른 순으로 정렬한다.
        for start, row, session, bookable in sorted(
                matches,
                key=lambda m: (not m[3], m[0])
        ):

            pid = str(row["performanceId"])

            if pid in seen:
                continue

            seen.add(pid)

            venue = row["venue"]
            place = venue["venueName"]

            if (
                    venue.get("address")
                    and re.search("어디|주소|위치", question)
            ):
                place += " (" + venue["address"] + ")"

            text = (
                f"{row['title']}은(는) "
                f"{start:%Y년 %m월 %d일 %H:%M}에 "
                f"{place}에서 열립니다."
            )

            price = session.get("minBaseAmount")

            if price is not None:
                text += f" 정가는 {price:,}원부터입니다."

            age = row.get("minAgeMonths")

            if age is not None and (
                    search.child
                    or re.search("나이|연령|아이", question)
            ):
                text += (
                    f" 관람 기준은 {age}개월 이상입니다."
                    if age else " 전체 관람가입니다."
                )

            if search.discount or "할인" in question:

                discounts = await client.get(
                    f"/api/performances/{pid}/discounts"
                )

                offers = []

                if discounts.is_success:

                    for rule in discounts.json():

                        if (
                                rule.get("sessionId") is not None
                                and str(rule["sessionId"])
                                != str(session["sessionId"])
                        ):
                            continue

                        value = (
                            f"{rule['ratePct']}%"
                            if rule["discountType"] == "RATE"
                            else f"{rule['fixedAmount']:,}원"
                        )

                        proof = (
                            " (증빙 필수·양도 불가)"
                            if rule.get("proofRequired")
                            else ""
                        )

                        offers.append(
                            f"{rule['discountName']} {value}{proof}"
                        )

                    text += (
                        " 조회된 할인 정책은 "
                        + ", ".join(offers)
                        + "입니다. 세부 적용 조건은 예매 화면에서 확인해 주세요."
                        if offers
                        else " 확인되는 할인 정책이 없습니다."
                    )

                else:
                    text += " 할인 정보는 지금 확인할 수 없습니다."

            if not bookable:
                text += " 이 회차는 현재 예매 기간이 아닙니다."

            replies.append(text)

            links.append({
                "title": row["title"],
                "id": pid,
                "session": (
                    str(session["sessionId"])
                    if bookable else None
                )
            })

            if len(links) == 3:
                break

        return {
            "answer": "\n\n".join(replies),
            "shows": links,
            "base": base
        }