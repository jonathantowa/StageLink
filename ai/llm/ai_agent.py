from llm.ollama import chat

GUIDE = """StageLink 공연 예매 및 티켓 양도 서비스의 AI 에이전트입니다.
한국어 존댓말로 간결하게 답하세요. 예매 내역은 내 예매, 모바일 티켓은 티켓 메뉴,
양도 등록과 거래 내역은 양도 메뉴에서 확인합니다. 양도받은 티켓은 재양도할 수 없습니다.
현재 회원 정보나 실시간 거래를 조회하거나 변경할 수 없습니다.
확인되지 않은 금액이나 정책은 추측하지 말고 개인정보와 QR을 요청하지 마세요."""


async def answer(question: str, context: str = "") -> str:
    content = f"앞서 문의한 내용: {context}\n현재 질문: {question}" if context else question
    return await chat([
        {"role": "system", "content": GUIDE},
        {"role": "user", "content": content},
    ])
