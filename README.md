<div align="center">



\# StageLink | 공식 티켓 양도를 지원하는 공연 예매 및 통합 관리 플랫폼



\*\*Spring Boot · React · Oracle · Python을 활용한 공연 예매 및 티켓 생명주기 통합 관리 웹 애플리케이션\*\*



!\[Java](https://img.shields.io/badge/Java-21-007396?style=flat-square\&logo=openjdk\&logoColor=white)

!\[Spring Boot](https://img.shields.io/badge/Spring\_Boot-4.1.1-6DB33F?style=flat-square\&logo=springboot\&logoColor=white)

!\[Spring Data JPA](https://img.shields.io/badge/Spring\_Data\_JPA-ORM-6DB33F?style=flat-square)

!\[Spring Security](https://img.shields.io/badge/Spring\_Security-Session-6DB33F?style=flat-square)

!\[Oracle](https://img.shields.io/badge/Oracle-26ai-C74634?style=flat-square)

!\[H2](https://img.shields.io/badge/H2-Development-09476B?style=flat-square)



!\[React](https://img.shields.io/badge/React-Frontend-61DAFB?style=flat-square\&logo=react\&logoColor=black)

!\[Vite](https://img.shields.io/badge/Vite-Build-646CFF?style=flat-square\&logo=vite\&logoColor=white)

!\[Python](https://img.shields.io/badge/Python-3.12-3776AB?style=flat-square\&logo=python\&logoColor=white)

!\[FastAPI](https://img.shields.io/badge/FastAPI-API-009688?style=flat-square\&logo=fastapi\&logoColor=white)

!\[Ollama](https://img.shields.io/badge/Ollama-Qwen3.5\_2B-475569?style=flat-square)

!\[OpenCV](https://img.shields.io/badge/OpenCV-QR\_Scanner-5C3EE8?style=flat-square\&logo=opencv)

!\[Toss Payments](https://img.shields.io/badge/Toss\_Payments-Test\_Payment-0064FF?style=flat-square)



\[프로젝트 개요](#1-프로젝트-개요) · \[개발 범위 및 구현 기여](#2-개발-범위-및-구현-기여) · \[시스템 아키텍처](#4-시스템-아키텍처) · \[핵심 구현](#5-핵심-구현) · \[트러블슈팅](#6-트러블슈팅) · \[실행 화면](#7-주요-기능-및-실행-화면) · \[실행 방법](#12-실행-방법)



</div>



<h3 align="center">프로젝트 시연 영상</h3>



<!-- 대표 시연 영상의 GitHub 첨부 링크 삽입 예정 -->



<p align="center"><em>공연 탐색, 좌석 선점, 결제, 모바일 티켓 발급, 공식 티켓 양도, 소유권 이전 및 현장 입장까지 티켓의 전체 생명주기를 시연합니다.</em></p>



\## 1. 프로젝트 개요



StageLink는 공연 예매 과정에서 발생하는 좌석 중복 판매 문제와 비공식 티켓 거래에서 발생할 수 있는 이중 판매, 입장 인증정보 복제 및 재사용 문제를 줄이기 위해 설계한 개인 프로젝트입니다.



일반적인 공연 예매 기능에 공식 티켓 양도 기능을 결합하여, 티켓의 소유권과 실제 입장 권한을 일치시키고 공연 등록부터 최종 관람객의 입장까지 일관된 데이터 관리가 가능하도록 구성했습니다.



\- \*\*개발 형태:\*\* 개인 포트폴리오 프로젝트

\- \*\*개발 기간:\*\* 2026년 12월

\- \*\*목표:\*\* 공연 예매와 공식 티켓 양도를 통합하고 티켓 소유권 및 입장 권한의 정합성을 확보

\- \*\*사용자:\*\* 일반 회원, 공연 주최자, 플랫폼 관리자

\- \*\*개발 방식:\*\* 요구사항 분석 → 시스템 및 데이터베이스 설계 → 도메인별 백엔드 구현 → React REST API 연동 → Python AI 연동 → Oracle 전환 및 통합 검증

\- \*\*데이터베이스:\*\* 최종 Oracle 기준 38개 테이블



\### 1.1 개발 배경



공연 예매 서비스에서는 한정된 좌석을 여러 사용자가 동시에 구매하기 때문에 동시성 제어와 결제 데이터의 정합성이 중요합니다.



또한 플랫폼 외부에서 이루어지는 개인 간 티켓 거래에서는 판매자가 기존 입장 인증정보를 계속 보유하거나 동일한 티켓을 여러 사람에게 판매할 가능성이 존재합니다.



StageLink는 이러한 문제를 플랫폼 내부의 공식 양도 절차와 서버 기반 입장 인증정보 관리로 해결하고자 했습니다.



\### 1.2 주요 차별화 요소



\- 좌석 선점 및 비관적 잠금을 활용한 중복 판매 방지

\- 공개 양도 및 지정 양도를 통한 공식 티켓 거래

\- 실구매가를 기준으로 한 양도 가격 제한

\- 티켓 소유권 이전과 기존 입장 인증정보 폐기

\- 개별 티켓 단위 할인, 양도 및 부분 취소

\- 최종 티켓 소유자의 환불 권리 관리

\- 공연 주최자의 가격 결정권과 관리자의 승인 권한 분리

\- 실제 공연 데이터를 활용한 AI 상담 및 자연어 공연 추천



\## 2. 개발 범위 및 구현 기여



개인 프로젝트로서 요구사항 정의, 데이터베이스 설계, 백엔드 구현, 프론트엔드 연동, AI 서비스 구성 및 통합 검증까지 전체 개발 과정에 참여했습니다.



\### 2.1 기획 및 설계



\- 공연 예매 및 공식 티켓 양도 서비스의 업무 규칙 정의

\- 일반 회원, 공연 주최자, 플랫폼 관리자별 권한 설계

\- 공연, 회차, 좌석, 예매, 결제, 티켓, 양도, 정산 및 환불 데이터 모델 설계

\- ERD, DFD 및 시스템 아키텍처 구성

\- 도메인별 패키지 구조와 계층별 책임 정의

\- 동시성 제어, 트랜잭션 및 멱등성 적용 범위 검토

\- 티켓 소유권 이전 및 입장 인증정보 관리 정책 수립



\### 2.2 백엔드 및 데이터베이스 구현



\- Spring Security 기반 회원 인증 및 역할별 접근 제어

\- Spring Data JPA 기반 도메인별 데이터 처리

\- 공연 및 회차 조회, 좌석 등급과 가격 관리

\- 좌석 선점 및 선점 만료 자동 처리

\- 결제 요청, 승인 검증 및 미완료 결제 복구

\- 모바일 티켓 발급 및 입장 인증정보 관리

\- 공개·지정 양도와 소유권 이전

\- 판매자 정산 데이터 및 거래 이력 관리

\- 개별 티켓 취소와 공연 회차 취소

\- 주최자 공연 등록 및 관리자 승인

\- H2 개발 환경 구축 및 Oracle 데이터베이스 전환



\### 2.3 프론트엔드 및 AI 연동



\- React 기반 사용자·주최자·관리자 화면 구성

\- Axios를 활용한 Spring Boot REST API 연동

\- 예매, 결제, 양도, 취소 및 입장 화면의 업무 흐름 연결

\- Python FastAPI 기반 AI 상담 및 공연 추천 서비스 구현

\- Ollama 로컬 LLM을 활용한 자연어 의도 분석

\- OpenCV 기반 웹캠 QR 스캐너 구현



\### 2.4 개발 도구 활용



개발 과정에서 ChatGPT와 Codex를 활용하여 요구사항 구체화, 코드 작성 및 수정, 프론트엔드 연동, 오류 분석과 코드 검토를 진행했습니다.



생성된 코드의 업무 규칙과 데이터 처리 방식은 직접 검토했으며, Gradle 및 React 빌드, 실제 브라우저 실행, REST API 응답과 Oracle 데이터 조회를 통해 주요 기능을 검증했습니다.



\## 3. 기술 스택



| 구분 | 기술 |

| --- | --- |

| Language | Java 21, JavaScript, Python 3.12 |

| Backend | Spring Boot 4.1.1, Spring MVC, Spring Data JPA |

| Security | Spring Security, 세션 인증, CSRF, 역할별 접근 제어 |

| Frontend | React, Vite, Axios, React Router, CSS |

| Database | Oracle Database 26ai Free, H2 |

| Concurrency | Pessimistic Lock, Transaction, Idempotency |

| Transaction | @Transactional, PlatformTransactionManager, TransactionTemplate |

| Payment | Toss Payments 테스트 결제, 모의 환불 |

| AI | FastAPI, Ollama, Qwen3.5 2B, 규칙 기반 정책 조회 및 공연 추천 |

| QR | 모바일 티켓 입장 인증정보, OpenCV |

| Build | Gradle Wrapper, npm |

| Development | IntelliJ IDEA, SQL\*Plus, Git, ChatGPT, Codex |

| Python Environment | Conda, Uvicorn, Pydantic, HTTPX |



AI 환경 및 실행 방법은 \[AI README](ai/README.md)를 참고하세요.



\## 4. 시스템 아키텍처



```mermaid

flowchart LR

&#x20;   U\["일반 회원"] --> R\["React"]

&#x20;   ORG\["공연 주최자"] --> R

&#x20;   ADM\["플랫폼 관리자"] --> R



&#x20;   R -->|"Axios / REST API"| S\["Spring Boot / Spring Security"]

&#x20;   S --> C\["Controller"]

&#x20;   C --> SV\["Service"]

&#x20;   SV --> J\["Spring Data JPA"]

&#x20;   J --> O\[("Oracle")]

&#x20;   J -. 개발 및 검증 .-> H\[("H2")]



&#x20;   SV --> P\["Toss Payments 테스트 API"]

&#x20;   SV --> M\["알림 및 이메일"]



&#x20;   R -->|"AI 서비스"| F\["FastAPI"]

&#x20;   F --> K\["서비스 정책 / FAQ"]

&#x20;   F --> L\["Ollama / Qwen3.5 2B"]

&#x20;   F -->|"공개 공연 REST API"| S



&#x20;   Q\["Python / OpenCV QR Scanner"] -->|"QR 입력"| R

```



React는 Axios를 통해 Spring Boot REST API를 호출합니다. Spring Security는 세션 인증과 역할별 접근 권한을 관리하며, Service에서는 로그인한 사용자와 요청 대상의 소유권 및 업무 처리 가능 여부를 검증합니다.



Python AI 서비스는 Oracle 데이터베이스에 직접 접근하지 않고 Spring Boot의 공개 공연 API를 이용합니다. 이를 통해 업무 데이터의 접근 경로를 일원화하고 AI 기능이 예매·결제·양도 데이터를 임의로 변경하지 않도록 구성했습니다.



\### 4.1 백엔드 계층 구조



```text

React

&#x20; → REST Controller

&#x20; → Service

&#x20; → Repository

&#x20; → Oracle / H2

&#x20; → Entity

&#x20; → DTO

&#x20; → JSON Response

```



| 계층 | 역할 |

| --- | --- |

| Controller | HTTP 요청 처리 및 화면 경로 관리 |

| REST Controller | REST API 요청 및 응답 처리 |

| Service | 업무 규칙 검증, 트랜잭션 및 데이터 처리 |

| Repository | Spring Data JPA 기반 데이터 접근 |

| Entity | 데이터베이스 테이블 매핑 |

| DTO | 요청 및 응답 데이터 전달 |



Service에서 업무 규칙과 데이터 처리 책임을 관리하며, 단순 조회에는 Spring Data JPA의 기본 메서드 및 파생 쿼리를 우선 활용했습니다.



\### 4.2 사용자별 역할



| 사용자 | 주요 권한 |

| --- | --- |

| 일반 회원 | 공연 조회, 예매, 결제, 티켓 조회, 공식 양도, 취소, AI 상담 |

| 공연 주최자 | 공연 등록 의뢰, 회차·가격·할인 설정, 판매 현황 확인, 현장 입장 처리 |

| 플랫폼 관리자 | 공연 승인·반려, 회차 취소, 회원 제재, 운영 현황 및 배너 관리 |



\## 5. 핵심 구현



\### 5.1 세션 인증 및 역할별 접근 제어



Spring Security의 세션 인증을 기반으로 일반 회원, 공연 주최자, 플랫폼 관리자의 접근 권한을 분리했습니다.



\- 회원가입 및 로그인·로그아웃

\- BCrypt 기반 비밀번호 암호화

\- CSRF 보호

\- 인증된 회원의 예매·티켓 소유권 검증

\- 담당 주최사의 공연에 대한 접근 권한 확인

\- 회원 제재 상태에 따른 예매·양도 제한

\- 회원 탈퇴 가능 조건 검증



핵심 서비스:



\- `MemberService`

\- `WithdrawalService`

\- `RestrictionService`



프론트엔드에서 메뉴나 버튼을 숨기는 것에만 의존하지 않고 서버에서도 해당 업무를 처리할 권한이 있는지 검증하도록 구성했습니다.



\### 5.2 공연 등록 및 관리자 승인



초기 설계에서는 관리자가 공연 회차와 가격을 설정하는 구조였으나, 공연 매출에 책임을 지는 주최자와 가격 결정권자가 일치하지 않는 문제가 있었습니다.



이를 개선하기 위해 주최자가 판매 조건을 직접 결정하고 관리자가 해당 조건을 검토하는 방식으로 변경했습니다.



```mermaid

flowchart TD

&#x20;   A\["주최자 공연 등록 의뢰"] --> B\["공연장 및 복수 회차 설정"]

&#x20;   B --> C\["좌석 등급 및 가격 설정"]

&#x20;   C --> D\["판매 기간 및 취소 마감 설정"]

&#x20;   D --> E\["할인정책 설정"]

&#x20;   E --> F\["승인 대기 데이터 저장"]

&#x20;   F --> G{"관리자 검토"}

&#x20;   G -->|"승인"| H\["공연 공개 및 회차 판매 활성화"]

&#x20;   G -->|"반려"| I\["반려 사유 등록"]

&#x20;   H --> J\["일반 회원 예매"]

```



핵심 메서드:



\- `BackofficeService.submit()`

\- `BackofficeService.validateSale()`

\- `BackofficeService.saveDraft()`

\- `BackofficeService.approveSales()`

\- `BackofficeService.review()`



별도의 JSON CLOB 컬럼에 판매 조건을 중복 저장하지 않고 기존 관계형 테이블과 상태값을 활용하여 승인 대기 및 공개 상태를 관리하도록 구성했습니다.



공연 회차의 시간 중복과 판매 기간, 가격 및 할인 조건도 서버에서 검증합니다.



\### 5.3 좌석 선점 및 동시성 제어



여러 사용자가 동일한 좌석을 동시에 선택하는 경우 단순 조회와 상태 변경만으로는 중복 예매가 발생할 수 있습니다.



이를 방지하기 위해 Spring Data JPA의 비관적 쓰기 잠금인 `PESSIMISTIC\_WRITE`를 적용했습니다.



```mermaid

sequenceDiagram

&#x20;   participant U as 사용자

&#x20;   participant S as ReservationService

&#x20;   participant R as Repository

&#x20;   participant D as Database



&#x20;   U->>S: 좌석 선점 요청

&#x20;   S->>S: 요청 회원 및 좌석 ID 검증

&#x20;   S->>S: 좌석 ID 오름차순 정렬

&#x20;   S->>R: 비관적 잠금 조회

&#x20;   R->>D: PESSIMISTIC\_WRITE

&#x20;   D-->>R: 잠금된 좌석 데이터

&#x20;   R-->>S: 좌석 반환

&#x20;   S->>S: 선점 가능 상태 재검증

&#x20;   S->>D: 예매 및 상세 데이터 생성

&#x20;   S->>D: 좌석 HELD 상태 변경

&#x20;   S-->>U: 선점 결과 반환

```



핵심 메서드:



\- `ReservationService.holdSeats()`

\- `ReservationService.validateBookingLimit()`

\- `ReservationService.validateSeatForHold()`

\- `ReservationService.expireHeldReservations()`



적용한 주요 처리 기준은 다음과 같습니다.



\- 로그인 회원과 요청 좌석 검증

\- 동일 회차의 좌석인지 확인

\- 중복 좌석 ID 및 구매 가능 매수 확인

\- 좌석 ID 정렬 후 순차 잠금

\- 잠금 획득 이후 좌석 상태 재검증

\- 예매 및 예매 상세 생성과 좌석 선점을 하나의 트랜잭션으로 처리

\- 10분 이내 결제가 완료되지 않은 선점 좌석 자동 반환



좌석 잠금 순서를 일정하게 유지하여 다중 좌석 선점 과정에서 교착 상태가 발생할 가능성을 줄이도록 설계했습니다.



동시성 제어 로직은 구현했으며, 대규모 동시 요청에 대한 부하 테스트는 향후 검증 범위입니다.



\### 5.4 트랜잭션 관리 및 선점 만료 처리



예매 생성, 결제 완료, 티켓 발급, 양도 완료 등 여러 테이블의 상태가 함께 변경되는 업무에는 트랜잭션을 적용했습니다.



일반 업무 처리에는 `@Transactional`을 활용하고, 만료 주문을 개별적으로 처리하는 배치 업무에서는 `PlatformTransactionManager`와 `TransactionTemplate`을 활용하는 방식을 적용했습니다.



```mermaid

flowchart TD

&#x20;   A\["만료 예매 주문 조회"] --> B\["주문별 반복 처리"]

&#x20;   B --> C\["개별 트랜잭션 시작"]

&#x20;   C --> D\["주문 및 좌석 잠금"]

&#x20;   D --> E\["만료 여부 재검증"]

&#x20;   E --> F\["예매 만료 및 좌석 반환"]

&#x20;   F --> G{"처리 결과"}

&#x20;   G -->|"성공"| H\["Commit"]

&#x20;   G -->|"실패"| I\["Rollback"]

&#x20;   H --> J\["다음 주문 처리"]

&#x20;   I --> J

```



전체 만료 주문을 하나의 트랜잭션으로 처리할 경우 특정 주문의 처리 실패가 다른 주문에 영향을 줄 수 있습니다.



주문별 트랜잭션으로 분리하여 실패 범위를 격리하고, 잠금이 유지되는 범위를 필요한 업무 단위로 제한하도록 구성했습니다.



\### 5.5 개별 좌석 할인 및 결제금액 검증



동일한 예매 주문에서도 실제 관람객마다 할인 자격이 다를 수 있으므로 주문 전체가 아닌 개별 좌석 단위로 할인 정책을 적용하도록 설계했습니다.



프로젝트에서 정의한 기본 할인 정책은 다음과 같습니다.



| 할인 유형 | 할인율 | 최대 적용 매수 |

| --- | --- | --- |

| 장애인 | 50% | 2매 |

| 국가유공자 | 50% | 2매 |

| 경로 | 30% | 1매 |

| 기초생활수급자 | 30% | 1매 |



위 할인은 StageLink에서 정의한 기본 정책이며, 모든 실제 공연에 적용되는 법정 할인 기준을 의미하지 않습니다.



추가 할인은 주최자가 공연별로 설정할 수 있도록 구성했습니다.



\- 조기 예매 할인

\- 정액 할인

\- 시간 할인

\- 재관람 할인

\- 청소년·학생 할인

\- 지역 할인



핵심 메서드:



\- `DiscountService.replace()`

\- `DiscountService.apply()`

\- `DiscountService.requiresProof()`

\- `PaymentService.calculatePaymentAmount()`



좌석당 하나의 할인 정책을 적용하고 할인 금액을 예매 상세에 기록합니다. 현장 증빙이 필요한 할인 티켓은 공식 양도를 제한하도록 구성했습니다.



결제금액은 프론트엔드에서 전달한 금액을 그대로 신뢰하지 않고 서버에서 좌석 가격과 할인 금액을 기준으로 계산합니다.



\### 5.6 결제 승인 및 장애 복구



Toss Payments 테스트 결제 환경을 이용하여 예매 및 공식 양도 결제 요청과 승인 처리를 구현했습니다.



핵심 메서드:



\- `PaymentService.requestPayment()`

\- `PaymentService.confirmPayment()`

\- `PaymentService.validateTossApproval()`

\- `PaymentService.calculatePaymentAmount()`

\- `PaymentService.requestTransferPayment()`

\- `PaymentService.recoverPendingPayments()`

\- `TransferService.recoverPaidOrders()`



```mermaid

flowchart TD

&#x20;   A\["결제 요청"] --> B\["서버 결제금액 계산"]

&#x20;   B --> C\["결제 대상 및 상태 검증"]

&#x20;   C --> D\["Toss Payments 테스트 결제"]

&#x20;   D --> E\["결제 승인 응답 검증"]

&#x20;   E --> F\["내부 결제 상태 반영"]

&#x20;   F --> G\["예매 확정 또는 양도 완료"]

&#x20;   F -. 내부 처리 실패 .-> H\["미완료 거래 복구 대상"]

&#x20;   H --> I\["외부 승인 및 내부 상태 재확인"]

&#x20;   I --> G

```



외부 결제 승인과 내부 데이터베이스 트랜잭션은 하나의 로컬 트랜잭션으로 완전히 묶을 수 없으므로 결제 승인 이후 내부 처리에 실패할 가능성을 고려했습니다.



결제 및 거래 상태, 멱등성 키, 복구 처리 로직을 활용하여 중복 처리와 미완료 거래에 대응하도록 구성했습니다.



정상적인 테스트 결제 승인과 후속 티켓 발급·양도 처리는 확인했으며, 서버 강제 종료를 포함한 장애 주입 테스트는 향후 개선 범위입니다.



\### 5.7 공식 티켓 양도 및 소유권 이전



공식 티켓 양도는 StageLink의 핵심 차별화 기능입니다.



플랫폼 외부에서 입장 인증정보만 전달하는 거래와 달리, 플랫폼 내부에서 실제 티켓 소유권과 입장 권한을 함께 이전하도록 설계했습니다.



| 구분 | 공개 양도 | 지정 양도 |

| --- | --- | --- |

| 구매 대상 | 구매 가능한 일반 회원 | 판매자가 지정한 회원 |

| 양도 가격 | 실구매가 이하 | 실구매가 기준 |

| 구매자 수수료 | 양도 금액의 10% | 양도 금액의 10% |

| 판매자 수수료 | 0원 | 0원 |

| 재발급 수수료 | 0원 | 0원 |

| 구매 절차 | 공개 목록에서 구매 신청 | 지정 회원의 수락 후 결제 |

| 소유권 이전 | 거래 완료 후 | 거래 완료 후 |



공식 양도 등록 전 판매자의 정산 계좌와 티켓 상태를 검증하고, 거래 당사자의 필수 약관 동의를 확인합니다.



핵심 메서드:



\- `TransferService.preview()`

\- `TransferService.register()`

\- `TransferService.purchase()`

\- `TransferService.validatePurchasable()`

\- `TransferService.complete()`

\- `TransferService.expireListings()`



```mermaid

flowchart TD

&#x20;   A\["판매자 양도 등록"] --> B\["소유권 및 양도 조건 검증"]

&#x20;   B --> C\["티켓 LOCKED"]

&#x20;   C --> D{"양도 유형"}

&#x20;   D -->|"공개"| E\["구매 신청"]

&#x20;   D -->|"지정"| F\["지정 회원 수락"]

&#x20;   E --> G\["구매자 결제"]

&#x20;   F --> G

&#x20;   G --> H\["결제 승인 및 거래 상태 재검증"]

&#x20;   H --> I\["기존 입장코드 폐기"]

&#x20;   I --> J\["티켓 소유자 변경"]

&#x20;   J --> K\["신규 입장코드 발급"]

&#x20;   K --> L\["소유권 이전 이력 저장"]

&#x20;   L --> M\["판매자 정산 데이터 생성"]

&#x20;   M --> N\["양도 거래 완료"]

```



양도 등록과 구매 과정에서는 티켓 및 거래 상태를 확인하여 동일한 티켓에 대한 중복 거래를 방지하도록 구성했습니다.



현재 프로젝트에서는 공식 양도로 취득한 티켓의 재양도를 제한합니다.



\### 5.8 입장 인증정보 폐기 및 재발급



티켓의 소유권이 이전되어도 이전 소유자가 기존 입장 인증정보를 계속 사용할 수 있다면 공식 양도의 의미가 약해집니다.



이를 해결하기 위해 티켓과 입장 인증정보를 별도 데이터로 관리하고 양도 완료 시 기존 인증정보를 폐기하도록 구성했습니다.



핵심 메서드:



\- `TicketAccessCodeService.issueInitialAccessCode()`

\- `TicketAccessCodeService.revokeForTransfer()`

\- `TicketAccessCodeService.reissueForTransfer()`

\- `TicketAccessCodeService.validateAccessCode()`



```mermaid

flowchart LR

&#x20;   A\["최초 구매자"] --> T\["Ticket"]

&#x20;   T --> C1\["Access Code v1 / ACTIVE"]



&#x20;   A -->|"공식 양도 완료"| B\["최종 구매자"]

&#x20;   B --> T2\["동일 Ticket / 소유자 변경"]

&#x20;   T2 --> C2\["Access Code v2 / ACTIVE"]



&#x20;   C1 --> R\["REVOKED"]

```



양도 완료 이후 동일한 티켓의 소유자는 구매자로 변경되고, 기존 인증정보는 `REVOKED`, 신규 인증정보는 `ACTIVE` 상태로 관리됩니다.



Oracle 통합 검증에서 공개 양도와 지정 양도 모두 소유자 변경 및 인증정보 버전 변경을 확인했습니다.



\### 5.9 판매자 정산 및 거래 당사자 동의



공식 양도 거래에서는 티켓 소유권과 판매대금 정산 권리를 구분했습니다.



\- 판매자 수수료 0원

\- 구매자 수수료 양도 금액의 10%

\- 티켓 재발급 수수료 0원

\- 인증된 정산 계좌 필요

\- 거래 당사자의 약관 동의 시각 및 버전 기록

\- 정산 중복 처리 방지를 위한 멱등성 키 관리



핵심 서비스:



\- `SettlementService`

\- `SettlementAccountService`



양도 거래가 완료되면 판매자는 티켓에 대한 권리를 상실하지만 플랫폼에 대한 판매대금 정산 권리는 유지합니다.



정산 데이터는 티켓 소유권과 별도로 관리하며, 실제 금융기관을 통한 판매대금 지급은 검증 범위에 포함하지 않았습니다.



\### 5.10 개별 티켓 취소 및 환불



한 번의 예매로 여러 티켓을 구매한 경우에도 개별 티켓을 선택하여 취소할 수 있도록 예매 마스터와 예매 상세를 분리했습니다.



핵심 메서드:



\- `CancellationService.previewCancellation()`

\- `CancellationService.calculateCancelFee()`

\- `CancellationService.requestCancellation()`



```text

취소 대상 티켓 선택

&#x20; → 소유권 및 취소 가능 여부 확인

&#x20; → 취소 수수료 계산

&#x20; → 예상 환불금액 안내

&#x20; → 사용자 취소 확정

&#x20; → 취소 및 환불 데이터 생성

&#x20; → 티켓 무효화

&#x20; → 입장 인증정보 폐기

&#x20; → 판매 좌석 반환

```



일반 예매의 취소 수수료는 해당 공연의 취소 정책을 기준으로 계산합니다.



Oracle 검증에서는 75,000원 티켓에 30% 취소 수수료를 적용하여 22,500원의 수수료와 52,500원의 모의 환불금액이 기록되는 것을 확인했습니다.



공식 양도로 취득한 티켓은 개인 사유에 의한 임의 취소를 제한합니다.



\### 5.11 공연 회차 취소 및 최종 소유자의 환불 권리



공식 양도 이후 공연이 취소되는 경우 최초 예매자와 현재 티켓 소유자가 서로 다를 수 있습니다.



StageLink는 티켓 소유권과 환불 권리를 일치시키기 위해 최종 티켓 소유자를 기준으로 환불하도록 설계했습니다.



```mermaid

flowchart TD

&#x20;   A\["최초 예매자"] -->|"공식 양도"| B\["최종 티켓 소유자"]

&#x20;   A --> C\["판매대금 정산 권리"]

&#x20;   B --> D\["티켓 소유권 및 관람 권리"]

&#x20;   E\["관리자 공연 회차 취소"] --> F\["최종 소유자 확인"]

&#x20;   F --> G\["양도 금액 및 구매자 수수료 전액 환불"]

&#x20;   G --> B

&#x20;   E --> H\["티켓 및 입장 인증정보 무효화"]

&#x20;   C --> I\["기존 판매자 정산 권리 유지"]

```



핵심 메서드:



\- `CancellationService.cancelSession()`



공식 양도 완료 후 공연이 취소되면 다음 정책을 적용합니다.



\- 최종 티켓 소유자에게 양도 금액과 구매자 수수료 전액 환불

\- 최초 예매자에게 별도 환불하지 않음

\- 완료된 양도 거래의 이력 유지

\- 판매자의 기존 정산 권리 유지

\- 해당 티켓 및 입장 인증정보 무효화

\- 취소된 회차와 정상 판매 회차 분리



실제 통합 검증에서는 공개 양도와 지정 양도가 완료된 동일 회차의 티켓 2매를 대상으로 모의 환불을 진행했습니다.



| 구분 | 공개 양도 | 지정 양도 |

| --- | --- | --- |

| 양도 금액 | 55,000원 | 75,000원 |

| 구매자 수수료 | 5,500원 | 7,500원 |

| 구매자 결제금액 | 60,500원 | 82,500원 |

| 공연 취소 환불액 | 60,500원 | 82,500원 |

| 판매자 정산금 | 55,000원 | 75,000원 |

| 양도 거래 상태 | COMPLETED 유지 | COMPLETED 유지 |

| 티켓 상태 | VOID | VOID |



위 거래에서 구매자에게 총 143,000원의 모의 환불이 기록되었으며 판매자 정산금 130,000원의 지급 대기 데이터가 유지되는 것을 확인했습니다.



이는 프로젝트의 업무 정책과 데이터 처리 결과이며 실제 금융기관을 통한 환불 및 정산 지급 결과는 아닙니다.



\### 5.12 QR 입장 인증 및 중복 입장 방지



현장 입장 과정에서는 모바일 티켓의 입장 인증정보를 서버에서 검증합니다.



핵심 메서드:



\- `EntryService.admit()`

\- `TicketAccessCodeService.validateAccessCode()`



검증 항목:



\- 입장 처리자의 담당 공연 여부

\- 티켓과 공연 회차의 일치 여부

\- 입장 인증정보의 유효 여부

\- 입장 가능 시간

\- 티켓 사용 및 취소 상태

\- 기존 입장 인증정보의 폐기 여부



별도의 전용 QR 리더기가 없는 개발 환경에서도 입장 기능을 시연할 수 있도록 Python과 OpenCV를 이용한 웹캠 QR 스캐너를 구현했습니다.



```text

모바일 티켓 QR

&#x20; → PC 웹캠

&#x20; → OpenCV QRCodeDetector

&#x20; → QR 문자열 추출

&#x20; → 입장 화면 입력

&#x20; → Spring Boot 입장 검증

&#x20; → 입장 완료

```



Python 스캐너는 QR 문자열을 인식하여 브라우저의 입장 입력란으로 전달합니다. 실제 티켓의 유효성 검증은 Python이 아닌 Spring Boot 서버에서 수행합니다.



실제 웹캠을 이용한 모바일 티켓 인식과 입장 완료 화면을 확인했습니다.



\### 5.13 AI 정책 기반 상담 및 도구 연동



초기 AI 상담에서는 LLM에 서비스 안내와 자연어 질문을 전달하는 방식을 사용했습니다.



그러나 서비스 정책과 다른 답변을 생성하거나 실제 등록되지 않은 공연명을 제시하는 문제가 확인되었습니다.



이를 개선하기 위해 확정된 서비스 정책, 공연 데이터 조회, 자연어 추천 및 일반 상담을 구분하여 처리하도록 구성했습니다.



```mermaid

flowchart TD

&#x20;   A\["사용자 자연어 질문"] --> B\["FastAPI"]

&#x20;   B --> C{"질문 유형"}

&#x20;   C -->|"확정 정책"| D\["Knowledge / FAQ"]

&#x20;   C -->|"공연 일정"| E\["Spring Boot 공개 공연 API"]

&#x20;   C -->|"공연 추천"| F\["Ollama 자연어 의도 분석"]

&#x20;   F --> G\["실제 공연 데이터 필터링 및 점수화"]

&#x20;   C -->|"일반 상담"| H\["서비스 정책 기반 LLM 응답"]

&#x20;   D --> I\["답변 반환"]

&#x20;   E --> I

&#x20;   G --> I

&#x20;   H --> I

```



주요 파일:



\- `ai/main.py`

\- `ai/llm/knowledge.py`

\- `ai/llm/ai\_agent.py`

\- `ai/llm/ollama.py`

\- `ai/services/recommend.py`



`knowledge.py`에는 서비스 정책과 핵심 FAQ 13개를 정의했습니다.



확정된 정책 질문은 LLM을 호출하지 않고 정형 답변을 반환하며, 명확한 오늘·내일 공연 조회는 Spring Boot API를 통해 직접 처리합니다.



AI가 임의로 공연명을 생성하지 않도록 실제 공연 조회 결과를 기반으로 제목, 장소, 일정, 가격 및 상세보기 링크를 구성합니다.



현재 구현은 규칙 기반 분기와 자연어 의도 분석을 결합한 도구 연동형 AI 상담 서비스입니다. 자율적인 다단계 업무 실행 에이전트나 벡터 검색 기반 RAG를 구현한 것은 아닙니다.



\### 5.14 자연어 기반 공연 추천



사용자가 자연어로 지역, 장르, 분위기 및 동행자 조건을 입력하면 Ollama를 이용하여 선호 조건을 분석하고 실제 예매 가능 공연과 비교합니다.



핵심 함수:



\- `available\_shows()` — 실제 예매 가능 공연 조회

\- `analyze()` — 자연어 선호 조건 분석

\- `match\_intent()` — 공연 조건 필터링 및 점수화

\- `recommend()` — AI 분석 실패 시 검색어 기반 추천



```text

자연어 질문

&#x20; → Ollama 구조화된 의도 분석

&#x20; → 장르·지역·분위기·동행자 조건 추출

&#x20; → Spring Boot 공연 API 조회

&#x20; → 예매 가능 공연 필터링

&#x20; → 조건별 점수 계산

&#x20; → 추천 공연 및 상세보기 링크 반환

```



예시 질문:



> 대구에서 친구와 함께 볼 수 있는 신나는 콘서트를 추천해줘.



통합 테스트에서는 대구 지역의 콘서트 3건과 실제 등록된 공연 ID 기반 상세보기 링크가 반환되는 것을 확인했습니다.



공연별 분위기 적합성에 대한 정량적 평가는 진행하지 않았으며, 별도의 머신러닝 추천 모델을 학습한 것은 아닙니다.



\## 6. 트러블슈팅



개발 및 통합 검증 과정에서 발생한 문제와 설계 개선 내용을 정리했습니다.



| 문제 | 원인 또는 확인한 부분 | 해결 |

| --- | --- | --- |

| 좌석 중복 판매 가능성 | 조회와 상태 변경 사이에 다른 요청이 접근할 수 있음 | 비관적 잠금 및 잠금 이후 상태 재검증 |

| 다중 좌석 잠금 충돌 가능성 | 요청마다 좌석 잠금 순서가 다를 수 있음 | 좌석 ID 오름차순 정렬 후 잠금 |

| 만료 주문 일괄 처리 실패 가능성 | 전체 주문이 하나의 트랜잭션에 포함될 경우 실패 범위 확대 | 주문별 독립 트랜잭션 처리 |

| 양도 후 기존 QR 사용 가능성 | 티켓 소유권과 입장 인증정보가 별도로 변경되지 않음 | 기존 인증정보 폐기 및 신규 버전 발급 |

| 주최자와 관리자의 가격 결정 권한 불일치 | 관리자가 회차와 판매가격을 결정하는 초기 구조 | 주최자 판매 조건 제출 및 관리자 승인 방식으로 개선 |

| 판매 조건의 중복 데이터 저장 가능성 | 별도 JSON 컬럼을 이용한 승인 대기 정보 저장 검토 | 기존 관계형 테이블과 상태값 활용 |

| Oracle 전환 후 기본 로그인 화면 표시 | 기존 SecurityFilterChain이 H2 프로파일에 제한됨 | 공통 인증 설정과 H2 전용 설정 분리 |

| Oracle 이전 후 일부 초기 티켓 QR 오류 | 초기 입장 인증정보가 H2 시연용 값으로 남아 있음 | 개발용 초기 티켓 인증정보 생성 절차 보완 |

| React 정적 이미지 404 | 프론트엔드 빌드 산출물과 정적 이미지 경로 불일치 | 프론트엔드 재빌드 및 정적 리소스 반영 |

| 공연 등록 시 회차 시간 충돌 | 동일 공연장의 회차 시작·종료 시간이 중복됨 | 서버의 회차 중복 검증 및 입력 조건 수정 |

| 공식 양도 환불 권리 혼동 | 최초 예매자와 최종 티켓 소유자의 권리 구분 필요 | 최종 소유자 환불과 판매자 정산 권리 분리 |

| AI 환불 정책 오답 | LLM이 확정되지 않은 정책을 자체적으로 생성 | 서비스 정책 및 FAQ 기반 정형 응답 |

| AI의 허위 공연명 생성 | 실제 데이터 조회 없이 자연어 답변 생성 | Spring Boot 공개 API 조회 결과 직접 반환 |

| 오늘 공연 조회 실패 | 일반 상담과 일정 조회의 질문 분류 오류 | 명확한 날짜 질문에 대한 규칙 기반 분기 |

| 전용 QR 리더기 부재 | 개발 환경에 현장 입장용 장비가 없음 | Python OpenCV 기반 웹캠 QR 스캐너 구현 |



위 항목에는 실제 발생한 오류와 개발 과정에서 사전에 발견하여 개선한 설계 문제가 함께 포함되어 있습니다.



동시성 및 장애 대응 설계의 구현과 대규모 부하·장애 상황에서의 검증 결과는 구분합니다.



\## 7. 주요 기능 및 실행 화면



| 영역 | 주요 기능 |

| --- | --- |

| 회원 인증 | 회원가입, 로그인, 로그아웃, 회원정보 수정, 탈퇴 |

| 공연 탐색 | 공연 목록, 검색, 장르별 조회, 공연 상세 |

| 공연 예매 | 회차 선택, 좌석 선택, 선점, 할인 적용 |

| 결제 | 서버 결제금액 계산, 테스트 결제 승인 |

| 모바일 티켓 | 티켓 발급, 보유 티켓 조회, 입장 인증정보 |

| 공개 양도 | 양도 등록, 공개 목록, 구매 및 소유권 이전 |

| 지정 양도 | 지정 회원 초대, 수락·거절, 결제 |

| 정산 | 정산 계좌 관리, 판매대금 정산 데이터 생성 |

| 취소 및 환불 | 개별 티켓 취소, 취소 수수료, 모의 환불 |

| 주최자 운영 | 공연 등록, 회차·가격·할인 설정, 입장 관리 |

| 관리자 운영 | 공연 승인·반려, 회차 취소, 회원 제재, 배너 관리 |

| 커뮤니티 | 공지, FAQ, 문의, 후기, 찜 |

| AI 상담 | 서비스 정책, 공연 일정·가격·장소 조회 |

| AI 추천 | 자연어 조건 기반 공연 추천 |

| QR 입장 | 웹캠 QR 인식 및 서버 입장 검증 |



\### 7.1 메인 페이지 및 공연 탐색



공연 홍보 배너와 장르별 공연 목록을 제공하며, 공연 상세 화면에서 회차 및 예매 가능 정보를 확인할 수 있도록 구성했습니다.



<!--

<p align="center">

&#x20; <img src="docs/img/main/main.png" alt="StageLink 메인 페이지" width="960">

</p>

<p align="center"><em>StageLink 메인 페이지</em></p>

\-->



\### 7.2 회원 인증 및 마이페이지



회원가입, 로그인, 회원정보 관리, 예매 내역, 보유 티켓 및 양도 거래 내역을 제공합니다.



<!--

<details>

<summary><strong>회원 인증 및 마이페이지</strong></summary>

<table>

&#x20; <tr>

&#x20;   <th>로그인</th>

&#x20;   <th>마이페이지</th>

&#x20; </tr>

&#x20; <tr>

&#x20;   <td><img src="docs/img/member/login.png" alt="로그인" width="460"></td>

&#x20;   <td><img src="docs/img/member/mypage.png" alt="마이페이지" width="460"></td>

&#x20; </tr>

</table>

</details>

\-->



\### 7.3 공연 상세 및 좌석 선택



공연 회차별 판매 좌석, 좌석 등급, 가격 및 예매 가능 상태를 표시합니다.



<!--

<details>

<summary><strong>공연 상세 및 좌석 선택 화면</strong></summary>

<table>

&#x20; <tr>

&#x20;   <th>공연 상세</th>

&#x20;   <th>좌석 선택</th>

&#x20; </tr>

&#x20; <tr>

&#x20;   <td><img src="docs/img/reservation/performance-detail.png" alt="공연 상세" width="460"></td>

&#x20;   <td><img src="docs/img/reservation/seat-select.png" alt="좌석 선택" width="460"></td>

&#x20; </tr>

</table>

</details>

\-->



\### 7.4 할인 적용 및 결제



선점한 좌석별로 할인 정책을 선택하고 최종 결제금액을 확인할 수 있습니다.



<!--

<details>

<summary><strong>할인 및 결제 화면</strong></summary>

<table>

&#x20; <tr>

&#x20;   <th>좌석별 할인 적용</th>

&#x20;   <th>결제 승인</th>

&#x20; </tr>

&#x20; <tr>

&#x20;   <td><img src="docs/img/payment/discount.png" alt="좌석별 할인" width="460"></td>

&#x20;   <td><img src="docs/img/payment/payment-success.png" alt="결제 승인" width="460"></td>

&#x20; </tr>

</table>

</details>

\-->



\### 7.5 모바일 티켓



결제 완료 후 개별 모바일 티켓을 발급하고 티켓의 소유자, 공연 회차, 좌석 및 입장 인증정보를 확인할 수 있습니다.



<!--

<p align="center">

&#x20; <img src="docs/img/ticket/mobile-ticket.png" alt="모바일 티켓" width="380">

</p>

\-->



\### 7.6 공개 양도



판매자가 보유 티켓을 공식 양도 목록에 등록하고 다른 회원이 해당 티켓을 구매할 수 있습니다.



<!--

<details>

<summary><strong>공개 양도 등록 및 구매</strong></summary>

<table>

&#x20; <tr>

&#x20;   <th>공개 양도 등록</th>

&#x20;   <th>공개 양도 목록</th>

&#x20; </tr>

&#x20; <tr>

&#x20;   <td><img src="docs/img/transfer/public-register.png" alt="공개 양도 등록" width="460"></td>

&#x20;   <td><img src="docs/img/transfer/public-list.png" alt="공개 양도 목록" width="460"></td>

&#x20; </tr>

</table>

</details>

\-->



\### 7.7 지정 양도



판매자가 지정한 회원에게 양도 요청을 전달하고, 해당 회원의 수락과 결제 이후 티켓 소유권을 이전합니다.



<!--

<details>

<summary><strong>지정 양도 요청 및 수락</strong></summary>

<table>

&#x20; <tr>

&#x20;   <th>지정 양도 등록</th>

&#x20;   <th>지정 양도 수락</th>

&#x20; </tr>

&#x20; <tr>

&#x20;   <td><img src="docs/img/transfer/designated-register.png" alt="지정 양도 등록" width="460"></td>

&#x20;   <td><img src="docs/img/transfer/designated-accept.png" alt="지정 양도 수락" width="460"></td>

&#x20; </tr>

</table>

</details>

\-->



\### 7.8 양도 거래 내역 및 정산



판매 및 구매 내역, 거래 상태, 약관 동의 정보와 판매자 정산 데이터를 확인할 수 있습니다.



<!--

<details>

<summary><strong>양도 거래 및 정산 화면</strong></summary>

<table>

&#x20; <tr>

&#x20;   <th>양도 거래 내역</th>

&#x20;   <th>정산 내역</th>

&#x20; </tr>

&#x20; <tr>

&#x20;   <td><img src="docs/img/transfer/transfer-history.png" alt="양도 거래 내역" width="460"></td>

&#x20;   <td><img src="docs/img/settlement/settlement-list.png" alt="정산 내역" width="460"></td>

&#x20; </tr>

</table>

</details>

\-->



\### 7.9 개별 티켓 취소 및 환불



취소할 티켓을 선택하고 예상 환불금액을 확인한 후 취소를 확정할 수 있습니다.



<!--

<details>

<summary><strong>취소 및 환불 화면</strong></summary>

<table>

&#x20; <tr>

&#x20;   <th>예상 환불금액 확인</th>

&#x20;   <th>취소 완료</th>

&#x20; </tr>

&#x20; <tr>

&#x20;   <td><img src="docs/img/cancellation/cancel-preview.png" alt="예상 환불금액" width="460"></td>

&#x20;   <td><img src="docs/img/cancellation/cancel-complete.png" alt="취소 완료" width="460"></td>

&#x20; </tr>

</table>

</details>

\-->



\### 7.10 공연 주최자 운영 화면



주최자는 공연 기본정보, 회차, 좌석 등급, 가격, 판매 기간 및 할인 정책을 직접 설정하여 관리자에게 승인을 요청할 수 있습니다.



<!--

<p align="center">

&#x20; <img src="docs/img/organizer/organizer-dashboard.png" alt="주최자 운영 화면" width="960">

</p>

<details>

<summary><strong>공연 등록 및 판매 조건 설정</strong></summary>

<table>

&#x20; <tr>

&#x20;   <th>공연 등록</th>

&#x20;   <th>회차 및 가격 설정</th>

&#x20; </tr>

&#x20; <tr>

&#x20;   <td><img src="docs/img/organizer/performance-register.png" alt="공연 등록" width="460"></td>

&#x20;   <td><img src="docs/img/organizer/sale-settings.png" alt="판매 조건 설정" width="460"></td>

&#x20; </tr>

</table>

</details>

\-->



\### 7.11 플랫폼 관리자 운영 화면



관리자는 주최자의 공연 등록 의뢰를 검토하고 승인 또는 반려하며, 운영 현황과 회차 취소 업무를 관리합니다.



<!--

<p align="center">

&#x20; <img src="docs/img/admin/admin-dashboard.png" alt="관리자 운영 화면" width="960">

</p>

<details>

<summary><strong>공연 승인 및 회차 취소</strong></summary>

<table>

&#x20; <tr>

&#x20;   <th>공연 승인</th>

&#x20;   <th>회차 취소</th>

&#x20; </tr>

&#x20; <tr>

&#x20;   <td><img src="docs/img/admin/performance-approval.png" alt="공연 승인" width="460"></td>

&#x20;   <td><img src="docs/img/admin/session-cancel.png" alt="회차 취소" width="460"></td>

&#x20; </tr>

</table>

</details>

\-->



\### 7.12 Python 웹캠 QR 입장 인증



모바일 티켓의 QR을 PC 웹캠으로 인식하고 서버 검증을 통해 현장 입장 처리까지 연결했습니다.



<!--

<details>

<summary><strong>웹캠 QR 입장 인증 시연</strong></summary>

<table>

&#x20; <tr>

&#x20;   <th>OpenCV QR 스캐너</th>

&#x20;   <th>입장 완료 화면</th>

&#x20; </tr>

&#x20; <tr>

&#x20;   <td><img src="docs/img/entry/qr-scanner.png" alt="QR 스캐너" width="460"></td>

&#x20;   <td><img src="docs/img/entry/admission-success.png" alt="입장 완료" width="460"></td>

&#x20; </tr>

</table>

</details>

\-->



\### 7.13 AI 상담 및 자연어 공연 추천



서비스 정책에 대한 정형 응답과 실제 공연 API 조회를 결합하여 이용 안내 및 공연 추천 기능을 제공합니다.



<!--

<table>

&#x20; <tr>

&#x20;   <th>AI 서비스 정책 상담</th>

&#x20;   <th>AI 자연어 공연 추천</th>

&#x20; </tr>

&#x20; <tr>

&#x20;   <td><img src="docs/img/ai/ai-agent.png" alt="AI 상담" width="460"></td>

&#x20;   <td><img src="docs/img/ai/ai-recommend.png" alt="AI 공연 추천" width="460"></td>

&#x20; </tr>

</table>

\-->



\### 7.14 반응형 웹 UI



PC 및 모바일 환경에서 공연 탐색, 예매 내역과 모바일 티켓을 이용할 수 있도록 화면을 구성했습니다.



<!--

<table>

&#x20; <tr>

&#x20;   <th>모바일 메인 화면</th>

&#x20;   <th>모바일 티켓 화면</th>

&#x20; </tr>

&#x20; <tr>

&#x20;   <td><img src="docs/img/responsive/mobile-main.png" alt="모바일 메인" width="310"></td>

&#x20;   <td><img src="docs/img/responsive/mobile-ticket.png" alt="모바일 티켓" width="310"></td>

&#x20; </tr>

</table>

\-->



\## 8. 프로젝트 구조



업무 도메인별로 백엔드 패키지를 구성하고 React 프론트엔드와 Python AI 서비스를 분리했습니다.



<details>

<summary>프로젝트 디렉터리 구조 보기</summary>



```text

StageLink/

├── build.gradle

├── settings.gradle

├── gradlew.bat

├── src/

│   └── main/

│       ├── java/

│       │   └── com/

│       │       └── stagelink/

│       │           └── api/

│       │               ├── member/

│       │               ├── performance/

│       │               ├── reservation/

│       │               ├── payment/

│       │               ├── ticket/

│       │               ├── transfer/

│       │               ├── cancellation/

│       │               ├── entry/

│       │               ├── backoffice/

│       │               ├── community/

│       │               └── notification/

│       └── resources/

├── front/

│   ├── package.json

│   ├── public/

│   └── src/

├── ai/

│   ├── main.py

│   ├── settings.py

│   ├── requirements.txt

│   ├── environment.yml

│   ├── README.md

│   ├── llm/

│   │   ├── ai\_agent.py

│   │   ├── knowledge.py

│   │   └── ollama.py

│   ├── services/

│   │   └── recommend.py

│   ├── tools/

│   │   └── qr\_scanner.py

│   ├── tests/

│   └── web/

└── docs/

&#x20;   ├── img/

&#x20;   └── video/

```



</details>



각 업무 도메인은 Controller, Service, Repository, Entity, DTO를 중심으로 책임을 분리했습니다.



위 구조는 핵심 업무 패키지와 주요 모듈을 중심으로 표시한 것이며 모든 파일을 나열하지는 않았습니다.



\### 8.1 주요 서비스 클래스



| 도메인 | 핵심 클래스 | 역할 |

| --- | --- | --- |

| member | MemberService | 회원 및 로그인 인증 |

| member | WithdrawalService | 회원 탈퇴 조건 검증 |

| member | RestrictionService | 회원 제재 및 업무 제한 |

| performance | PerformanceService | 공연·회차·좌석 조회 |

| performance | DiscountService | 할인정책 및 할인 계산 |

| reservation | ReservationService | 좌석 선점 및 예매 |

| reservation | CaptchaService | 인증문자 생성 및 검증 |

| payment | PaymentService | 결제 요청·승인·복구 |

| payment | SettlementService | 판매대금 정산 |

| payment | SettlementAccountService | 정산 계좌 관리 |

| ticket | TicketService | 개별 티켓 발급 및 조회 |

| ticket | TicketAccessCodeService | 입장 인증정보 관리 |

| transfer | TransferService | 공식 양도 및 소유권 이전 |

| cancellation | CancellationService | 개별 취소 및 회차 취소 |

| entry | EntryService | 현장 입장 검증 |

| backoffice | BackofficeService | 주최자·관리자 업무 |

| backoffice | BannerService | 홍보 배너 관리 |

| community | CommunityService | 공지·FAQ·문의·후기·찜 |

| notification | NotificationService | 서비스 알림 |

| notification | MailService | 이메일 발송 |



\## 9. 데이터베이스 설계



최종 Oracle 데이터베이스는 총 38개 테이블로 구성했습니다.



개발 초기에는 H2를 활용하여 업무 기능과 데이터 관계를 검증했으며, 이후 Oracle 환경으로 전환하여 주요 거래 시나리오를 통합 검증했습니다.



\### 9.1 주요 데이터 관계



```mermaid

erDiagram

&#x20;   MEMBER ||--o{ RESERVATION : creates

&#x20;   PERFORMANCE ||--o{ PERFORMANCE\_SESSION : contains

&#x20;   PERFORMANCE\_SESSION ||--o{ SESSION\_SEAT : provides

&#x20;   PERFORMANCE\_SESSION ||--o{ RESERVATION : receives



&#x20;   RESERVATION ||--o{ RESERVATION\_ITEM : contains

&#x20;   SESSION\_SEAT ||--o{ RESERVATION\_ITEM : references

&#x20;   RESERVATION\_ITEM ||--o| TICKET : issues



&#x20;   MEMBER ||--o{ TICKET : owns

&#x20;   TICKET ||--o{ TICKET\_ACCESS\_CODE : manages

&#x20;   TICKET ||--o{ TRANSFER\_LISTING : lists

&#x20;   TRANSFER\_LISTING ||--o{ TRANSFER\_ORDER : receives



&#x20;   TRANSFER\_ORDER ||--o| SETTLEMENT : generates

&#x20;   SETTLEMENT\_ACCOUNT ||--o{ SETTLEMENT : receives

&#x20;   TICKET ||--o{ TICKET\_TRANSFER\_HISTORY : records



&#x20;   PERFORMANCE ||--o{ DISCOUNT\_RULE : defines

&#x20;   CANCELLATION ||--o{ CANCELLATION\_ITEM : contains

&#x20;   PAYMENT ||--o{ REFUND : refunds

```



위 ERD는 예매, 티켓, 공식 양도 및 환불의 핵심 업무 관계를 설명하기 위해 단순화한 도식입니다.



\### 9.2 데이터 분리 기준



| 설계 대상 | 분리 목적 |

| --- | --- |

| 공연과 공연 회차 | 동일 공연의 복수 일정 및 판매 조건 관리 |

| 물리 좌석과 회차별 좌석 | 동일 공연장 좌석의 회차별 판매 상태 관리 |

| 예매와 예매 상세 | 개별 좌석 할인, 티켓 발급 및 부분 취소 |

| 티켓과 입장 인증정보 | 소유권 이전에 따른 인증정보 폐기 및 재발급 |

| 양도 등록과 양도 주문 | 판매 의사와 실제 거래 상태 분리 |

| 양도 주문과 정산 | 티켓 소유권과 판매대금 지급 권리 분리 |

| 취소와 환불 | 업무상 취소 처리와 금융상 환불 기록 분리 |

| 할인정책과 예매 상세 | 정책 정의와 실제 적용된 할인 이력 분리 |



\### 9.3 데이터 정합성 관리



\- PK, FK, UNIQUE, CHECK 및 NOT NULL 제약조건 활용

\- Entity와 데이터베이스 컬럼의 매핑 관리

\- 금액 및 상태값에 대한 서버 검증

\- 티켓 소유권 이전 이력 관리

\- 결제·양도·취소·정산의 상태 분리

\- Oracle 문자열 BYTE·CHAR 길이 차이 고려

\- UTC 기준 시각 저장 및 한국 표준시 표시

\- 이미지 파일과 데이터베이스 경로 정보 분리



Oracle 환경에서는 `ddl-auto=none`을 사용하여 애플리케이션 실행 시 기존 테이블 구조가 자동으로 변경되지 않도록 구성했습니다.



\### 9.4 주요 상태 관리



| 대상 | 주요 상태 |

| --- | --- |

| 회차별 좌석 | AVAILABLE, HELD, SOLD, BLOCKED |

| 예매 | PENDING, CONFIRMED, CANCELLED 등 |

| 티켓 | ACTIVE, LOCKED, VOID 등 |

| 입장 인증정보 | ACTIVE, REVOKED 등 |

| 양도 등록 | OPEN, LOCKED, CLOSED 등 |

| 양도 주문 | PENDING\_ACCEPTANCE, PENDING\_PAYMENT, PAID, COMPLETED 등 |

| 정산 | PENDING, PROCESSING, PAID, FAILED 등 |

| 취소 및 환불 | 처리 상태 및 완료 시각 관리 |



상태값은 각 업무의 진행 상황을 구분하기 위해 사용하며, 실제 상태 변경 가능 조건은 Service에서 검증하도록 구성했습니다.



\## 10. 주요 API



\### 10.1 Spring Boot REST API



| 경로 | 용도 |

| --- | --- |

| `/api/members/me` | 현재 회원 조회 및 관리 |

| `/api/performances` | 공개 공연 목록 조회 |

| `/api/performances/{performanceId}/discounts` | 공연 할인정책 조회 |

| `/api/reservations` | 예매 및 좌석 선점 관련 업무 |

| `POST /api/organizer/shows` | 주최자 공연 등록 의뢰 |



\### 10.2 Python FastAPI



| 경로 | 용도 |

| --- | --- |

| `GET /ai-agent` | AI 상담 화면 |

| `GET /recommend` | AI 공연 추천 화면 |

| `POST /api/ai-agent` | 자연어 상담 및 공연 조회 |

| `POST /api/recommend` | 자연어 공연 추천 |



전체 API의 세부 경로, HTTP Method, 요청 및 응답 데이터는 각 REST Controller와 프론트엔드 API 호출 코드를 기준으로 확인합니다.



\## 11. 검증 결과



개발 과정에서 Gradle 및 React 빌드, Oracle 데이터 조회, 실제 브라우저 거래와 Python AI 응답을 통해 주요 정상 시나리오를 검증했습니다.



\### 11.1 빌드 및 실행 환경



| 검증 항목 | 결과 |

| --- | --- |

| Gradle 백엔드 빌드 | 성공 기록 확인 |

| React Vite 빌드 | 성공 기록 확인 |

| Spring Boot Oracle 프로파일 실행 | 정상 기동 |

| Oracle 데이터베이스 전환 | 38개 테이블 확인 |

| Python FastAPI 실행 | 정상 기동 |

| Ollama 로컬 모델 실행 | 자연어 응답 확인 |

| Python 수정 파일 문법 검사 | 성공 |

| OpenCV QR 스캐너 실행 | 실제 웹캠 QR 인식 확인 |



Gradle 빌드는 개발 과정에서 `-x test` 옵션을 사용한 기록을 포함하므로 전체 자동화 테스트가 통과했다는 의미는 아닙니다.



\### 11.2 공연 등록 및 예매 통합 검증



신규 공연을 주최자 계정으로 등록하고 관리자 승인 이후 실제 예매를 진행했습니다.



| 검증 항목 | 결과 |

| --- | --- |

| 신규 공연 등록 | 승인 대기 데이터 생성 |

| 복수 회차 등록 | 회차 2건 생성 |

| 회차별 판매 좌석 생성 | 각 312석 |

| 좌석 등급 및 가격 | 회차별 설정값 반영 |

| 할인정책 | 기본 할인 및 선택 할인 반영 |

| 관리자 승인 | 공연 공개 및 회차 판매 활성화 |

| 좌석 선점 | 2석 HELD 상태 확인 |

| 결제 승인 | 139,000원 테스트 결제 승인 |

| 예매 확정 | CONFIRMED 상태 확인 |

| 모바일 티켓 발급 | 개별 티켓 2매 생성 |

| 판매 좌석 | SOLD 상태 확인 |



\### 11.3 공식 양도 통합 검증



| 검증 항목 | 공개 양도 | 지정 양도 |

| --- | --- | --- |

| 양도 등록 | 확인 | 확인 |

| 양도 가격 | 55,000원 | 75,000원 |

| 구매자 결제 | 60,500원 | 82,500원 |

| 거래 완료 | COMPLETED | COMPLETED |

| 티켓 소유권 이전 | 확인 | 확인 |

| 기존 입장코드 | REVOKED | REVOKED |

| 신규 입장코드 | ACTIVE | ACTIVE |

| 인증정보 버전 | v1 → v2 | v1 → v2 |

| 정산 데이터 생성 | 55,000원 | 75,000원 |

| 정산 상태 | PENDING | PENDING |



\### 11.4 취소 및 환불 통합 검증



| 검증 항목 | 결과 |

| --- | --- |

| 일반 예매 취소 | 완료 |

| 일반 예매 결제금액 | 75,000원 |

| 취소 수수료 | 22,500원 |

| 일반 예매 모의 환불 | 52,500원 |

| 취소 티켓 상태 | VOID |

| 기존 입장코드 | REVOKED |

| 취소 좌석 | AVAILABLE |

| 관리자 회차 취소 | CANCELLED |

| 공개 양도 티켓 모의 환불 | 60,500원 |

| 지정 양도 티켓 모의 환불 | 82,500원 |

| 최초 예매자 별도 환불 | 발생하지 않음 |

| 판매자 정산 권리 | 유지 |

| 동일 공연의 다른 회차 | OPEN 유지 |



\### 11.5 AI 기능 검증



| 테스트 질문 | 확인 결과 |

| --- | --- |

| 공식 양도로 구매한 티켓의 공연이 취소되면 누구에게 환불되나요? | 최종 소유자 환불 및 판매자 정산 권리 유지 안내 |

| 오늘 공연 뭐 있어? | 실제 공연 3건, 일정, 장소, 가격 및 예매 링크 반환 |

| 대구에서 친구와 함께 볼 수 있는 신나는 콘서트를 추천해줘. | 대구 지역 콘서트 3건 및 상세보기 링크 반환 |



초기 AI 답변에서 발생한 서비스 정책 오답과 허위 공연정보 생성 문제를 수정한 이후 위 질문에 대한 정상 응답을 확인했습니다.



\### 11.6 현장 입장 검증



Python OpenCV 웹캠 스캐너를 이용하여 모바일 티켓의 QR을 인식하고 실제 입장 화면에 전달했습니다.



\- 웹캠 QR 인식 성공

\- 입장 화면으로 인증정보 전달 성공

\- 서버 입장 처리 성공

\- 입장 완료 메시지 및 입장 인원 증가 확인



\### 11.7 검증 범위 및 한계



위 결과는 실제 개발 환경에서 확인한 주요 정상 거래 시나리오를 기준으로 합니다.



다음 항목은 별도의 검증 또는 운영 환경 구축이 필요합니다.



\- 대규모 동시 예매 및 양도 요청 부하 테스트

\- 결제 승인 직후 서버 장애를 발생시키는 복구 테스트

\- 중복 요청 및 기존 QR 재사용에 대한 추가 자동화 테스트

\- 실제 PG 환불 및 금융기관 정산 지급

\- 모든 권한 조합에 대한 보안 테스트

\- AI 복합 질문과 추천 품질에 대한 정량적 평가

\- 이메일 발송 실패 및 재시도 시나리오 검증



\## 12. 실행 방법



\### 12.1 환경 준비



다음 개발 환경을 준비합니다.



\- JDK 21

\- Node.js 및 npm

\- Oracle Database 26ai Free 또는 H2

\- Python 3.12 기반 Conda 환경

\- Ollama 및 Qwen3.5 2B 모델



데이터베이스 비밀번호, 결제 API 비밀키, 입장 인증정보 생성용 비밀값 등은 로컬 환경변수 또는 환경별 설정을 이용합니다.



\### 12.2 Backend



프로젝트 루트에서 실행합니다.



```powershell

.\\gradlew.bat bootRun

```



H2 개발 프로파일을 이용할 경우:



```powershell

.\\gradlew.bat bootRun --args="--spring.profiles.active=h2"

```



Oracle 환경을 이용할 경우:



```powershell

.\\gradlew.bat bootRun --args="--spring.profiles.active=oracle"

```



Oracle 접속 주소, 계정 및 비밀번호는 자신의 환경에 맞게 설정해야 합니다.



신규 데이터베이스에서는 프로젝트의 스키마 및 필요한 초기 데이터를 적용합니다. 기존 데이터가 존재하는 환경에서는 초기화 SQL을 무조건 재실행하지 않습니다.



테스트를 제외한 빌드 확인:



```powershell

.\\gradlew.bat clean build -x test

```



\### 12.3 Frontend



프로젝트 루트에서 `front` 디렉터리로 이동합니다.



```powershell

cd front

```



의존성 설치:



```powershell

npm install

```



개발 서버 실행:



```powershell

npm run dev

```



프론트엔드 빌드:



```powershell

npm run build

```



Spring Boot와 React 개발 서버의 기본 접속 주소는 다음과 같습니다.



| 서비스 | 접속 주소 |

| --- | --- |

| Spring Boot | http://localhost:8080 |

| React 개발 서버 | http://localhost:5173 |

| FastAPI | http://127.0.0.1:8000 |

| Ollama | http://127.0.0.1:11434 |



실제 포트 및 프록시 설정은 로컬 환경에 따라 달라질 수 있습니다.



\### 12.4 AI 서비스



Conda 환경을 생성합니다.



```powershell

conda env create -f ai/environment.yml

```



가상환경 활성화:



```powershell

conda activate ai

```



AI 디렉터리 이동:



```powershell

cd ai

```



필요한 Python 패키지를 설치합니다.



```powershell

python -m pip install -r requirements.txt

```



Ollama 모델 설치:



```powershell

ollama pull qwen3.5:2b

```



FastAPI 실행:



```powershell

python main.py

```



AI 상담 화면은 `http://127.0.0.1:8000/ai-agent`, 공연 추천 화면은 `http://127.0.0.1:8000/recommend`에서 확인할 수 있습니다.



Spring Boot 서버가 실행 중이어야 실제 공연 조회 및 추천 기능을 이용할 수 있습니다.



세부 환경변수 및 실행 설정은 \[AI README](ai/README.md)를 참고하세요.



\### 12.5 Python 웹캠 QR 스캐너



Windows 환경에서 Python OpenCV 기반 QR 스캐너를 실행할 수 있습니다.



OpenCV 설치:



```powershell

python -m pip install opencv-python

```



AI 디렉터리에서 실행:



```powershell

python tools/qr\_scanner.py

```



공연 주최자 계정으로 로그인하여 해당 회차의 입장 화면을 열고 QR 입력란에 포커스를 둡니다.



모바일 티켓 QR을 웹캠에 비추면 인식된 문자열이 입력란으로 전달됩니다.



현재 스캐너는 Windows의 키보드 입력 및 클립보드 기능을 이용하므로 활성 창과 입력 위치를 확인해야 합니다.



\## 13. 개선 방향



\### 13.1 동시성 및 트랜잭션 검증



\- 동일 좌석에 대한 다중 사용자 동시 예매 테스트

\- 동일 양도 티켓에 대한 동시 구매 테스트

\- 잠금 대기 시간 및 교착 상태 발생 조건 검증

\- 트랜잭션 실패 및 주문별 복구 테스트 확대



\### 13.2 결제 및 정산 안정성



\- 외부 결제 승인 이후 서버 장애 상황 검증

\- 결제·환불·정산 멱등성 자동화 테스트

\- 실제 PG 환불 API 연동

\- 금융기관 또는 정산 서비스 연동

\- 정산 실패 및 재시도 처리 검증



\### 13.3 보안 및 운영



\- 사용자 역할 및 데이터 소유권 검증 테스트 확대

\- 기존 입장 인증정보 재사용 및 중복 입장 테스트

\- 환경별 비밀정보 관리 강화

\- 운영 모니터링 및 장애 대응 체계 구축

\- 대량 공연 및 예매 데이터에 대한 조회 성능 측정



\### 13.4 AI 서비스 고도화



\- 서비스 정책 및 FAQ 데이터 확장

\- 복합 질문에 대한 의도 분석 개선

\- 실제 조회 결과와 자연어 답변의 일치 여부 검증

\- 공연 분위기 및 동행자 조건에 대한 추천 품질 개선

\- 서비스 정책 검색을 위한 RAG 도입 검토

\- 다단계 도구 호출 및 결과 검증 구조 확장



\### 13.5 서비스 확장



\- 이상 거래 탐지

\- 양도 거래 분쟁 처리

\- 운영 감사 이력 강화

\- 실제 공연 데이터 연동

\- 접근성 및 모바일 사용성 개선



\---



<div align="center">



\*\*StageLink\*\*



공연을 예매하는 순간부터 공식 양도를 통한 소유권 이전, 최종 관람객의 현장 입장까지.



\*\*티켓의 전체 생명주기를 관리하는 공연 예매 및 공식 양도 플랫폼\*\*



</div>

