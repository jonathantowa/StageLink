import httpx

from settings import settings


async def chat(messages: list[dict[str, str]], *, schema: dict | None = None) -> str:
    # GPU 배분은 Ollama에 맡기고 CPU 스레드와 문맥 길이를 제한한다.
    payload = {
        "model": settings.ollama_model,
        "messages": messages,
        "stream": False,
        "think": False,
        "keep_alive": settings.ollama_keep_alive,
        "options": {
            "num_ctx": settings.ollama_num_ctx,
            "num_predict": settings.ollama_num_predict,
            "num_thread": settings.ollama_num_thread,
            "temperature": settings.ai_temperature,
        },
    }
    if schema is not None:
        payload["format"] = schema
        payload["options"]["temperature"] = 0
    async with httpx.AsyncClient(base_url=settings.ollama_base_url,
                                 timeout=settings.ollama_timeout, trust_env=False) as client:
        response = await client.post("/api/chat", json=payload)
        response.raise_for_status()
        return response.json()["message"]["content"].strip()
