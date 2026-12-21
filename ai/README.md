# StageLink AI

Python 3.12.16 환경에서 FastAPI와 Jinja2를 사용한다. 현재 로컬 단독 화면과 Ollama 단일 질문 연결 코드를 작성했다. Spring 및 React 연동은 후속 작업이다. 실제 모델 구동과 응답은 아직 검증하지 않았다.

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

- main.py, settings.py, data_source.py — 실행 및 라우팅, 환경설정, 향후 Spring 연동
- llm/ai_agent.py, llm/ollama.py — 서비스 안내와 모델 통신
- services/ — recommend, compare, risk 기능별 구현 예정
- web/templates/ — base.html, ai-agent.html, recommend.html, compare.html, risk.html
- web/static/ — css/ai.css, js/ai.js
- tests/ — 화면별 테스트

## 향후 연동

React에서 조건을 입력하면 Spring이 로그인 상태와 접근 권한을 확인한다. Spring은 조회한 데이터 중 필요한 값만 내부 FastAPI에 전달한다. Python은 Jinja 템플릿으로 결과 HTML을 만들고 React는 응답을 sandbox 속성이 빈 iframe의 srcDoc에 표시한다. 조회 버튼과 실제 예매·취소·양도 이동은 React가 맡는다.

Python에 세션 쿠키, QR, 계좌번호, DB 접속 정보를 전달하지 않는다. 템플릿의 자동 이스케이프를 유지하고 모델 답변은 일반 텍스트로 출력한다. 공통 CSS는 템플릿에 포함한다. AI 응답이 늦어져도 예매와 양도는 계속 사용할 수 있게 한다.

## 1. 취소와 양도 금액 비교

가장 먼저 시연할 기능이다. 내 티켓에서 희망 양도 가격을 입력하면 지금 취소할 때의 환불액, 양도 성공 시 수령액, 다음 수수료 변경 시점과 예상 환불액을 한눈에 보여 준다.

- 기존 GET /api/transfers/preview/{ticketId}의 TransferService.preview와 TransferPreviewDTO를 사용한다. 취소 금액은 CancellationService.previewCancellation과 같은 예매 상세 기준인지 확인한다.
- Spring에서 소유권, 양도 상한, 수수료 및 마감 시간을 검증하고 금액을 계산한다. 부족한 값은 Spring의 견적 응답에서 보완한다. Python은 차액을 비교하고 선택 이유를 설명한다.
- 예를 들어 양도 성공 시 95,000원, 지금 취소 시 85,500원이라면 차액은 9,500원이다. 팔리지 않을 가능성과 취소 수수료가 바뀌는 시각도 함께 안내한다.
- 무료 거래의 0원과 조회 불가를 구분한다. 취소 또는 양도가 불가능하면 사유를 표시한다. 모델이 응답하지 않아도 비교표는 표시한다.
- 검증 항목은 금액 동일, 무료, 마감 직전과 직후, 다른 회원 티켓 차단, 실제 취소 견적과의 일치다.

## 2. 조건에 맞는 공연 추천

“이번 주말 대전에서 10만 원 이하로 볼 수 있는 뮤지컬”을 지역, 날짜, 예산, 장르로 나눈다. Qwen 3.5 2B로 조건을 추출하고 사용자가 수정할 수 있게 한다.

- PerformanceService.selectPerformanceList의 공개 공연과 회차를 먼저 좁힌다. GET /api/performances 목록만으로는 예매 가능 가격을 확정할 수 없다.
- 후보 회차에 한해 GET /api/performances/{performanceId}/sessions/{sessionId}/prices 및 회차별 판매 가능 좌석을 대조한다. 예산 내 등급이 매진이면 해당 등급 가격으로 추천하지 않는다.
- 한국 시간 기준으로 예매 기간을 확인하고, 조건이 일치하는 이유를 공연별로 표시한다. 결과가 없으면 완화할 조건을 제안한다. 모델 장애 시 직접 선택한 필터로 검색한다.
- 검증 항목은 지역 중복, 주말 경계, 매진, 비공개 공연 제외, 가격 미확인과 결과 없음이다.

## 3. 관리자 이상 거래 검토

관리자가 반복 선점 후 만료되는 거래를 먼저 살펴볼 수 있도록 기간별 건수와 근거를 보여 준다.

- OperationsService.dashboard의 전체 요약만으로는 회원별 패턴을 판단할 수 없다. 관리자 전용 Spring 집계 API가 필요하다.
- transfer_order와 transfer_listing을 기준으로 주문별 최종 결과를 한 번만 집계한다. 상태 이력과 payment_history는 원인 확인에 사용한다. 판매자 철회, 지정 양도 거절, 결제 실패와 선점 만료를 구분한다.
- Python에는 가명 식별자와 집계값만 보낸다. 우선 건수와 비율을 표시한다. 데이터가 충분해진 뒤 scikit-learn의 IsolationForest 적용 여부를 평가한다. 자동 제재는 하지 않는다.
- 검증 항목은 일반 회원 접근 차단, 재시도 중복 집계 방지, 소량 데이터와 정상 취소의 오판 방지다.
