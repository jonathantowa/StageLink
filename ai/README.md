# StageLink AI

FastAPI와 Ollama를 이용해 일반 사용자에게 이용 안내와 공연 추천을 제공한다.

## 기존 ai 환경에서 실행

Miniconda Prompt에서 다음 명령을 순서대로 실행한다.

```bat
cd /d C:\PersonalProject\stageLink\ai
conda activate ai
python --version
python -m pip install -r requirements.txt
python -m pip check
ollama list
python main.py
```

Ollama 앱을 먼저 실행한다. 목록에 qwen3.5:2b가 없을 때만 `ollama pull qwen3.5:2b`를 실행한다. 새 PC에서는 ai 폴더에서 `conda env create -f environment.yml`로 환경과 의존성을 함께 설치하고 .env.example을 .env로 복사한다. 기존 환경은 다시 만들 필요가 없다.

- http://127.0.0.1:8000/ai-agent 에서 질문한다. 모델은 질문할 때만 호출한다.
- 답변 생성 중 다른 터미널의 `ollama ps`에서 PROCESSOR 열을 확인한다. `nvidia-smi`로 GPU 사용량을 확인한다.
- PC가 느리면 .env에서 OLLAMA_NUM_CTX=1024, OLLAMA_NUM_PREDICT=128로 줄이고 Python을 다시 실행한다. 단일 프로세스를 유지한다.
- 사용 후 `ollama stop qwen3.5:2b`로 모델을 내릴 수 있다.
- `python -m pytest -q`는 HTML 화면 응답만 검사한다. 모델을 호출하지 않는다.

## 구성

- main.py에서 화면과 API 요청을 받고 settings.py에서 환경 변수를 읽는다.
- /ai-agent 화면은 web/static/js/ai.js에서 /api/ai-agent로 질문을 보낸다. llm/ai_agent.py가 안내 지침을 구성한다.
- React는 FastAPI의 /recommend 화면을 iframe으로 표시한다. 별도 브라우저에서도 http://127.0.0.1:8000/recommend 로 접속할 수 있다. HTML 파일을 직접 열면 레이아웃과 기본 안내를 확인할 수 있다.
- FastAPI는 SPRING_BASE_URL의 공개 GET /api/performances에서 공연 정보를 조회한다. H2와 Oracle 연결 설정은 Spring Boot에서만 관리한다. Python에 DB 접속 정보가 필요하지 않다.
- services/recommend.py는 직접 입력과 추천 검색어를 Ollama로 먼저 분석한다. 장르와 지역을 필터로 적용하고 분위기·동행자·키워드로 예매 가능한 공연을 정렬한다. 모델 오류나 시간 초과 시 검색어 방식으로 전환하고 화면에 표시한다.
- 두 기능의 모델 통신은 llm/ollama.py에서 처리한다. 좌석 재고와 가격은 공연 예매 화면에서 확인한다.
