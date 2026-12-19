# StageLink 백엔드 개발 지침

최종 개정일: 2026-12-19
현재 개발 단계: 21~23회차 수동 통합 테스트 이후 보완 작업과 24~27회차 연동을 진행했다. 현재 수정본은 정적 검토 단계이며 빌드·H2 통합 검증은 남아 있다.

새 세션은 24.1.1절의 검증 범위와 24.2절의 잔여 작업을 먼저 확인한다. 22절과 24.1절은 이전 회차 기록이다. 문서 장 번호·API 번호·패키지 순서와 개발 회차를 구분한다. 실행 전 2.3절을 지킨다.

## 모든 업무의 최우선 개발 원칙 (2026-12-17)

- 과도한 코드를 작성하지 않는다. 같은 검사를 여러 계층에서 반복하거나 불필요한 if, else, try-catch, Mapper, Validator, DTO 및 클래스를 추가하지 않는다.
- 권한, 소유권, 상태, 중복, 동시성 및 거래 무결성 검증은 유지한다. 새로운 기술과 복잡한 구조는 실제 필요성을 확인하고 협의한다.
- React는 화면 구성, 입력 검사, Axios 통신을 담당한다. React Router는 내부 화면 이동, ReactController는 최초 진입·직접 URL 접근·새로고침을 담당한다. RestController는 요청 수신, @Valid 또는 @Validated 검증, Service 호출 및 응답 반환을 맡는다.
- DTO는 데이터 전달과 기본 입력 제약 선언, Service는 업무 로직과 트랜잭션 및 변환, Repository는 JPA 데이터 접근, Entity는 테이블 매핑을 담당한다.
- Git 작업 안내는 IntelliJ IDEA 한국어판의 메뉴와 화면을 우선한다.
- ChatGPT는 Java 백엔드 설계·코드 작성 지원, H2 및 REST API 검증 절차와 연동 명세를 담당한다. 사용자가 IntelliJ에서 직접 코드를 작성한다.
- Codex는 실제 프로젝트 독립 검토와 요청받은 React·Axios·라우팅·UI 작업을 담당한다. 변경 전 대상 파일과 이유를 알린다. 화면 작업을 이유로 Java, 보안 설정, DB 스키마를 임의로 변경하지 않는다.
- 15회차부터는 Java 구현과 H2·API 검증을 먼저 진행하고 화면 연동은 별도 요청으로 진행한다. 빌드 및 실행 검증은 2.3절을 따르며 Git 커밋과 병합은 사용자가 직접 한다.

## 1. 프로젝트 개요

StageLink는 공연 예매 및 공식 티켓 양도 서비스를 제공하는 프로젝트다.

주요 기능은 다음과 같다.

- 회원가입, 로그인, 회원정보 관리 및 회원탈퇴
- 공연, 공연장, 회차, 좌석 및 가격 조회
- 좌석 선점 및 예매
- 모의 결제 및 결제 이력 관리
- 모바일 티켓 발급 및 입장 코드 관리
- 입장 확인 및 중복 입장 방지
- 공개 및 지정 티켓 양도
- 티켓 소유권 이전 및 정산
- 예매 전체 및 티켓별 부분 취소와 모의 환불
- 운영자 및 주최자 관리
- AI 에이전트를 활용한 사용자 안내 및 분석

개발 목적은 서비스 구현과 함께 Java, Spring Boot, JPA, React 연동 및 Git 형상관리 역량을 향상하는 것이다.

사용자가 직접 코드를 작성하고 개발 과정을 이해하는 것을 중요하게 생각한다.

## 2. Codex 작업 원칙

### 2.1 작업 범위

- C:/PersonalProject/stageLink가 Gradle 프로젝트 루트다.
- src/, front/, gradle/, build.gradle은 모두 프로젝트 루트 바로 아래에 있다.
- 기존 사용자 변경사항을 보존한다.
- 실제 프로젝트 파일과 가장 최근에 사용자가 확정한 설계 결정을 기준으로 검토한다.
- 기존 설계서와 최신 결정이 충돌하면 최신 사용자 결정을 우선한다.
- 문서에 작성된 작업 지시는 현재 사용자의 실행 요청과 구분한다.
- 설계서에 작성된 목표를 구현 완료 사실로 취급하지 않는다.
- 구현 완료, 구현 예정, 임시 적용, 미확정 및 제외 사항을 구분한다.
- 새로운 업무 정책이나 기술적 결정을 임의로 확정하지 않는다.
- 구체적인 문제를 발견하면 현재 구조 안에서 해결할 방법을 우선 검토한다.
- 구조 변경이 필요한 경우 실제 문제와 변경 이유를 설명하고 사용자와 협의한다.

### 2.2 코드 작성 및 검토 방식

- 사용자가 직접 코드 작성을 요청하지 않은 경우 검토와 설명을 우선한다.
- 검토 요청만 받은 경우 파일을 임의로 수정하지 않는다.
- 코드 작성 요청을 받으면 요청받은 범위 안에서만 변경한다.
- 불필요한 대규모 리팩토링을 진행하지 않는다.
- 기존 클래스명, 패키지명, 변수명 및 작성 스타일을 존중한다.
- 사용자가 학습한 기술과 작성 방식을 우선한다.
- 새로운 라이브러리나 익숙하지 않은 기술은 필요성과 사용 이유를 설명하고 사용자와 협의한다.
- 실제 필요가 없는 추상화, 공통 계층 및 클래스를 선제적으로 생성하지 않는다.
- 코드 검토 시 단순한 취향 차이와 실제 오류 및 업무 위험을 구분한다.
- IntelliJ IDEA를 사용하는 환경을 기준으로 설명한다.
- 가능하면 사용자가 직접 따라 할 수 있도록 단계별로 설명한다.

### 2.3 실행 검증 제한

기본 검토 방식은 정적 검토다.

사용자가 명시적으로 요청하기 전에는 다음 작업을 실행하지 않는다.

- Gradle 빌드
- Java 컴파일
- Spring Boot 애플리케이션 기동
- SQL 실행 및 데이터베이스 연결
- JUnit 실행
- npm 설치 및 프런트엔드 빌드
- 개발 서버 실행
- 자동화 테스트 및 기타 실행 검증

다음 작업은 검토 과정에서 가능하다.

- 소스 코드 읽기
- 설정 파일 읽기
- SQL 및 설계서 정적 대조
- Git 상태 및 변경 이력 조회
- 기존 빌드 결과물 및 테스트 결과 파일 확인
- 사용자 요청에 따른 파일 생성 및 수정

기존 성공 기록을 현재 변경사항의 실행 성공으로 대체하지 않는다.

실행 검증 요청을 받은 경우 허용된 범위에서만 실행하고 성공, 실패, 미실행 항목을 구분하여 보고한다.

### 2.4 보안 및 민감정보

- DB 비밀번호, Git 인증 토큰, 실제 사용자 비밀번호 및 인증정보를 코드나 로그에 기록하지 않는다.
- QR 토큰 원문 및 입장 인증정보를 로그에 남기지 않는다.
- 민감정보가 포함된 파일을 그대로 출력하지 않는다.
- application-local.properties 및 .env 등 개인 설정은 Git 관리 대상에서 제외한다.
- .gitignore 설정만으로 이미 추적되는 민감정보가 보호된다고 가정하지 않는다.
- Git 인증 토큰과 서비스 사용자 인증은 별개로 관리한다.

## 3. 개발환경 및 사용 기술

### 3.1 백엔드

| 구분 | 기술 |
|---|---|
| IDE | IntelliJ IDEA |
| Language | Java 21 |
| Framework | Spring Boot 4.1.1 |
| Build Tool | Gradle Wrapper 9.9.3 |
| Architecture | Spring MVC |
| ORM | Spring Data JPA, Hibernate |
| Template Engine | Thymeleaf |
| Security | Spring Security |
| Development DB | H2 Database |
| Target DB | Oracle Database 26ai |
| JDBC Driver | ojdbc17 |
| Test | JUnit |
| Packaging | 실행형 JAR |
| Encoding | UTF-8 |
| Version Control | Git |
| OS | Windows |

Java, Spring Boot, Gradle 버전은 현재 프로젝트 선언 기준을 유지한다.

호환성을 검토하지 않고 버전을 임의로 변경하지 않는다.

### 3.2 프런트엔드

- React 19.3.1
- React DOM 19.3.1
- React Router 8.5.1
- Bootstrap 5.3.8
- Lucide React 1.67.0
- qrcode.react 4.2.0 (사용자 승인 후 설치)
- Vite
- @vitejs/plugin-react
- Axios 공통 인스턴스 및 요청·응답 인터셉터 적용 (회원·공연 API)

프런트엔드 의존성의 실제 설치 버전은 package-lock.json을 기준으로 확인한다.

React Router를 내부 화면 이동에 유지하고 업무별 Spring MVC Controller는 최초 진입 및 새로고침을 처리한다.

- 모든 날짜 선택 화면은 공연 예매와 동일한 front/src/common/Calendar.jsx 및 Calendar.css를 사용한다. 날짜·시간 입력은 DateField를 사용하고 화면에는 한국 시간을 표시한다.

### 3.3 AI 개발환경

후속 AI 프로젝트의 설계 기준은 다음과 같다.

- Python 3.12.16
- Miniconda3
- FastAPI
- Ollama
- Qwen 3.5 2B
- scikit-learn

현재 설치 및 연동 완료 상태로 간주하지 않는다.

AI 기능은 Java 핵심 업무 기능을 안정화한 후 구현한다.

## 4. 의존성 관리

### 4.1 주요 의존성

현재 build.gradle의 다음 의존성을 기준으로 개발한다.

- spring-boot-starter-data-jpa
- spring-boot-h2console
- h2
- ojdbc17
- spring-boot-starter-thymeleaf
- spring-boot-starter-webmvc
- spring-boot-starter-actuator
- spring-security-crypto
- spring-boot-starter-security
- spring-boot-starter-validation
- lombok
- spring-boot-devtools

테스트 의존성은 다음과 같다.

- spring-boot-starter-data-jpa-test
- spring-boot-starter-security-test
- spring-boot-starter-thymeleaf-test
- spring-boot-starter-webmvc-test
- junit-platform-launcher
- Lombok 테스트 관련 설정

Spring Boot와 Gradle의 기존 의존성 관리 방식을 유지한다.

spring-security-crypto는 Security Starter와 전이 의존성이 중복될 가능성이 있으므로 실제 의존성 그래프를 확인한 후 판단한다.

사용자와 협의 없이 제거하지 않는다.

### 4.2 초기 개발 범위에서 제외하는 기술

- Bearer JWT
- OAuth2 Resource Server
- JOSE
- JJWT
- springdoc-openapi
- Swagger UI
- ArchUnit
- QueryDSL
- 별도 Workflow 계층
- 불필요한 Service 인터페이스 및 Impl 구조
- 직접 SQL 기반 업무 데이터 접근
- JdbcTemplate 기반 업무 로직
- 별도 scheduler 패키지
- 강제적인 global/common 계층
- 공통 성공 응답 wrapper
- 커스텀 공통 오류 응답 wrapper
- 별도 오류 전용 패키지 및 오류 페이지

다음 기술은 실제 요구사항이 발생한 경우 사용자와 협의한다.

- Redis
- Flyway
- Liquibase
- Testcontainers
- 추가 QR 라이브러리 등 모든 신규 라이브러리는 설치 전에 반드시 사용자 승인을 받는다.
- 기타 외부 라이브러리

스키마 초기화 SQL, 시드 SQL 및 검증 목적의 SQL은 업무 데이터 접근 제한과 구분한다.

## 5. 시스템 아키텍처

### 5.1 기본 구성

하나의 Spring Boot 애플리케이션에서 업무 영역을 분리한다.

Java 애플리케이션은 Spring MVC 기반 계층형 구조를 사용한다.

화면 요청과 업무 데이터 요청을 구분한다.

```text
최초 접속·직접 URL 접근·새로고침

Browser
    ↓
Spring Security
    ↓
XReactController
    ↓
Thymeleaf 업무별 진입 HTML
    ↓
React Router → React JSX
```

```text
업무 데이터 요청

React JSX
    ↓
Axios
    ↓
Spring Security
    ↓
XRestController
    ↓
XService
    ↓
XRepository
    ↓
JPA / Hibernate
    ↓
Database
```

### 5.2 화면 처리 구조

13회차 확정 기준(2026-12-16): React SPA(CSR)와 React Router를 유지한다. 업무별 HTML은 동일한 React 앱의 진입점이며 화면 본문은 JSX로 구성한다.

- 최초 진입, 주소 직접 입력, 새로고침은 Spring Security를 거쳐 업무별 ReactController가 처리한다. 동일 업무에서 같은 HTML을 반환하는 경로는 하나의 메서드에 @GetMapping 배열로 등록한다.
- 내부 이동은 Link, NavLink, useNavigate, Navigate를 사용한다. React Router가 URL에 맞는 JSX를 표시하며 화면 이동만으로 HTML을 다시 요청하지 않는다. 새로고침 후 회원 상태는 서버 세션을 통해 복구한다.
- /member는 MemberDetail.jsx가 담당한다. 나의 활동·알림 관리·고객센터의 준비 중 메뉴 8개는 ComingSoon.jsx의 pendingMenus를 App.jsx와 공유한다. 현재 이 메뉴는 내부 이동용이며, 직접 접근·새로고침은 해당 업무를 개발할 때 구현한다.
- Axios는 필요한 업무 데이터를 /api 아래의 RestController에 요청한다. 화면 표시와 별개로 서버가 인증, 권한, 소유권을 검증한다.
- 화면 경로와 API 경로를 분리한다. /api, 정적 리소스, 미등록 경로에 일괄 SPA fallback을 적용하지 않는다.
- 사용자가 명시적으로 요청하지 않으면 백엔드 코드를 수정하지 않는다. 미구현 업무의 Controller와 패키지를 사전 생성하지 않는다.

### 5.3 업무 처리 구조

```text
Controller → Service → Repository → DB
```

- Controller는 요청을 받고 Service를 호출한다.
- Service는 업무 규칙, 권한 검증, DTO 변환 및 트랜잭션을 담당한다.
- Repository는 JPA를 사용하여 데이터베이스에 접근한다.
- Entity는 데이터베이스 테이블과 매핑한다.
- DTO는 요청 및 응답 데이터를 전달한다.
- Controller에서 Repository를 직접 호출하지 않는다.
- 별도 Workflow 계층을 추가하지 않는다.
- Controller 간 직접 호출로 업무 로직을 구현하지 않는다.

## 6. 프로젝트 디렉터리 구조

```text
stageLink/
├── front/
│   ├── public/
│   ├── src/
│   ├── index.html
│   ├── package.json
│   ├── package-lock.json
│   └── vite.config.js
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       ├── security/
│   │   │       │   └── config/
│   │   │       │       └── SecurityConfig.java
│   │   │       └── stagelink/
│   │   │           └── api/
│   │   │               ├── StageLinkApplication.java
│   │   │               ├── controller/
│   │   │               │   └── MainReactController.java
│   │   │               ├── member/
│   │   │               └── performance/
│   │   └── resources/
│   │       ├── static/
│   │       │   └── react/
│   │       ├── templates/
│   │       │   ├── main/
│   │       │   │   └── main_axiosreact.html
│   │       │   ├── member/
│   │       │   │   └── member_axiosreact.html
│   │       │   └── performance/
│   │       │       └── performance_axiosreact.html
│   │       ├── application.properties
│   │       ├── application-h2.yml
│   │       ├── application-oracle.yml
│   │       ├── schema-h2.sql
│   │       └── data-h2.sql
│   └── test/
│       └── java/
│           └── com/stagelink/api/
├── docs/
├── gradle/
├── build.gradle
├── settings.gradle
├── gradlew
├── gradlew.bat
├── .gitignore
├── .gitattributes
└── AGENTS.md
```

위 트리는 14회차의 주요 경로다. 7절의 후속 업무 트리는 설계 참고용이며 해당 업무를 시작한 후 필요한 파일만 작성한다.

Python AI 프로젝트는 추후 루트의 ai/ 디렉터리 구성을 검토한다.

Java의 com.stagelink.api.ai 패키지와 Python 프로젝트를 구분한다.

## 7. 백엔드 업무별 패키지 구조

### 7.1 기본 패키지

```text
com.stagelink.api
└── 업무별 패키지
    ├── controller
    ├── service
    ├── repository
    ├── entity
    └── dto
```

업무 기능마다 실제로 필요한 하위 패키지만 생성한다.

모든 업무에 동일한 패키지 및 클래스를 기계적으로 생성하지 않는다.

과거 설계서의 booking, billing, workflow 및 별도 domain 상위 계층을 기준으로 재배치하지 않는다.

### 7.2 회원 및 인증 관리

```text
member/
├── controller/
│   ├── MemberReactController.java
│   └── MemberRestController.java
├── service/
│   └── MemberService.java
├── repository/
│   ├── MemberRepository.java
│   ├── MemberRestrictionRepository.java
│   └── OrganizerRepository.java
├── entity/
│   ├── Member.java
│   ├── MemberRestriction.java
│   └── Organizer.java
└── dto/
    └── MemberDTO.java
```

회원가입, 로그인, 회원정보 조회·수정·탈퇴, 회원 제재 및 주최자 정보를 담당한다.

### 7.3 공연 및 회차 관리

14회차 구현 클래스는 총 15개다. Category, Venue, Performance, PerformanceSession별 Entity·DTO·Repository 12개와 PerformanceService, PerformanceReactController, PerformanceRestController를 사용한다. 15회차에 좌석·등급·가격 조회를 연동했다. 아래 트리는 설계 참고용이며 현재 구현은 실제 소스를 확인한다.

```text
performance/
├── controller/
│   ├── PerformanceReactController.java
│   └── PerformanceRestController.java
├── service/
│   └── PerformanceService.java
├── repository/
│   ├── PerformanceRepository.java
│   ├── PerformanceSessionRepository.java
│   ├── VenueRepository.java
│   ├── SeatRepository.java
│   ├── SeatGradeRepository.java
│   ├── SessionPriceRepository.java
│   ├── DiscountRuleRepository.java
│   └── CategoryRepository.java
├── entity/
│   ├── Performance.java
│   ├── PerformanceSession.java
│   ├── Venue.java
│   ├── Seat.java
│   ├── SeatGrade.java
│   ├── SessionPrice.java
│   ├── DiscountRule.java
│   └── Category.java
└── dto/
    ├── CategoryDTO.java
    ├── VenueDTO.java
    ├── PerformanceDTO.java
    └── PerformanceSessionDTO.java
```

공연, 공연장, 회차, 좌석 기본정보, 좌석 등급, 가격, 할인 정책 및 카테고리를 담당한다.

### 7.4 좌석 선점 및 예매 관리

```text
reservation/
├── controller/
│   ├── ReservationReactController.java
│   └── ReservationRestController.java
├── service/
│   └── ReservationService.java
├── repository/
│   ├── ReservationRepository.java
│   ├── ReservationItemRepository.java
│   └── SessionSeatRepository.java
├── entity/
│   ├── Reservation.java
│   ├── ReservationItem.java
│   └── SessionSeat.java
└── dto/
    └── ReservationDTO.java
```

회차별 좌석 상태, 좌석 선점, 예매 및 예매 상세를 담당한다.

Seat는 물리적인 공연장 좌석이고 SessionSeat는 특정 회차의 좌석 상태다.

### 7.5 결제 및 정산 관리

```text
payment/
├── service/
│   └── PaymentService.java
├── repository/
│   ├── PaymentRepository.java
│   ├── PaymentHistoryRepository.java
│   └── SettlementRepository.java
├── entity/
│   ├── Payment.java
│   ├── PaymentHistory.java
│   └── Settlement.java
└── dto/
    └── PaymentDTO.java
```

모의 결제, 결제 상태, 결제 이력 및 정산 데이터를 담당한다.

예매 결제와 양도 결제의 화면은 각각 해당 업무 프런트엔드에 유지한다.

결제 API의 Controller 소유 위치는 실제 업무 흐름과 API 계약에 따라 결정한다.

### 7.6 티켓 및 입장 코드 관리

```text
ticket/
├── controller/
│   ├── TicketReactController.java
│   └── TicketRestController.java
├── service/
│   └── TicketService.java
├── repository/
│   ├── TicketRepository.java
│   └── TicketAccessCodeRepository.java
├── entity/
│   ├── Ticket.java
│   └── TicketAccessCode.java
└── dto/
    └── TicketDTO.java
```

티켓 발급, 현재 소유권, 티켓 상태 및 입장 코드를 담당한다.

### 7.7 입장 관리

```text
entry/
├── controller/
│   ├── EntryReactController.java
│   └── EntryRestController.java
├── service/
│   └── EntryService.java
└── dto/
    └── EntryDTO.java
```

입장 담당자의 권한, 담당 회차, 티켓 및 입장 코드 유효성을 검증한다.

Ticket, TicketAccessCode 및 관련 Repository를 중복 생성하지 않는다.

필요한 티켓 관련 Entity와 Repository는 ticket 패키지의 기존 클래스를 활용한다.

### 7.8 공식 양도 관리

```text
transfer/
├── controller/
│   ├── TransferReactController.java
│   └── TransferRestController.java
├── service/
│   └── TransferService.java
├── repository/
│   ├── TransferPolicyRepository.java
│   ├── TransferListingRepository.java
│   ├── TransferOrderRepository.java
│   ├── TicketTransferHistoryRepository.java
│   └── TransferStatusHistoryRepository.java
├── entity/
│   ├── TransferPolicy.java
│   ├── TransferListing.java
│   ├── TransferOrder.java
│   ├── TicketTransferHistory.java
│   └── TransferStatusHistory.java
└── dto/
    └── TransferDTO.java
```

공개 및 지정 양도, 양도 정책, 매물, 주문, 소유권 이전 및 상태 이력을 담당한다.

### 7.9 취소 및 환불 관리

```text
cancellation/
├── controller/
│   ├── CancellationReactController.java
│   └── CancellationRestController.java
├── service/
│   └── CancellationService.java
├── repository/
│   ├── CancellationRepository.java
│   ├── CancellationItemRepository.java
│   ├── RefundRepository.java
│   ├── CancellationPolicyRepository.java
│   └── CancellationFeeRuleRepository.java
├── entity/
│   ├── Cancellation.java
│   ├── CancellationItem.java
│   ├── Refund.java
│   ├── CancellationPolicy.java
│   └── CancellationFeeRule.java
└── dto/
    └── CancellationDTO.java
```

예매 취소, 취소 상세, 취소 정책, 수수료 및 모의 환불을 담당한다.

### 7.10 AI 연동

```text
ai/
├── controller/
│   ├── AiReactController.java
│   └── AiRestController.java
├── service/
│   └── AiService.java
└── dto/
    └── AiDTO.java
```

Java 백엔드와 Python FastAPI 간의 요청 및 응답을 관리한다.

별도 AI 업무 Entity 및 Repository를 사전 생성하지 않는다.

### 7.11 패키지 관리 원칙

- 클래스 트리는 업무별 구현 목표다. React 시연 화면이나 준비 중 메뉴가 있어도 미구현 업무의 패키지·Controller를 미리 만들지 않는다.
- 현재 개발 기능에 해당하는 클래스부터 순차적으로 작성한다.
- 현재 schema-h2.sql은 settlement_account를 포함한 42개 테이블이다. Oracle 전환과 실제 Oracle 검증은 별도 진행한다.
- 전체 Entity를 일괄 생성하지 않는다.
- 동일한 Entity 및 Repository를 여러 업무 패키지에 중복 생성하지 않는다.
- 화면이 없는 내부 처리 전용 기능에 ReactController를 강제하지 않는다.
- 구현 대상 테이블마다 Entity, DTO, Repository를 하나씩 두는 것을 기본으로 한다. 기존 클래스는 재사용하고 Service와 Controller는 관련 업무를 묶어 구성한다. 후속 설계 트리의 DTO 예시는 전체 목록이 아니다.
- 추가 관리자 및 부가 기능 패키지는 구현 단계에서 결정한다.
- FK 관계나 디렉터리 구조만으로 코드의 순환 참조 여부를 단정하지 않는다.
- Service 주입 관계와 실제 메서드 호출 방향을 함께 검토한다.

## 8. Java 코드 작성 규칙

### 8.1 네이밍 규칙

| 구분 | 작성 규칙 | 예시 |
|---|---|---|
| 패키지 | 소문자 | member |
| 클래스 | PascalCase | MemberService |
| 변수 | camelCase | memberId |
| 메서드 | camelCase | findMember |
| 상수 | UPPER_SNAKE_CASE | MAX_TICKET_COUNT |
| Entity | 단수형 | Member |
| DTO | 대문자 DTO 접미사 | MemberDTO |
| Repository | Repository 접미사 | MemberRepository |
| Service | Service 접미사 | MemberService |
| 화면 Controller | ReactController 접미사 | MemberReactController |
| REST Controller | RestController 접미사 | MemberRestController |
| DB 테이블 | 단수형 snake_case | session_seat |
| DB 컬럼 | snake_case | session_seat_id |

CRUD 메서드명과 실제 API 경로는 기능별 구현 시 사용자와 확정한 규칙을 따른다.

기존에 확정되지 않은 명칭을 임의로 전체 프로젝트에 적용하지 않는다.

### 8.2 기본 개발 원칙

- 불필요한 코드 중복은 줄인다.
- 지나치게 복잡한 추상화는 피한다.
- 클래스별 책임을 명확하게 유지한다.
- 기존 수업에서 학습한 구조와 클래스 작성 방식을 우선한다.
- 하나의 업무를 구현하기 위해 불필요한 클래스를 늘리지 않는다.
- 주석은 업무 의도 및 주의사항 등 필요한 내용을 중심으로 작성한다.

## 9. Entity 및 JPA 규칙

### 9.1 Entity 기본 작성 방식

```java
@Entity
@Table(name = "member")
@Getter
@Setter
@NoArgsConstructor
public class Member {

}
```

- Jakarta Persistence 어노테이션을 사용한다.
- 필드 접근 방식을 사용한다.
- @Table로 실제 테이블명을 명시한다.
- @Column으로 실제 컬럼명을 명시한다.
- PK는 @Id를 사용한다.
- PK 생성 전략은 실제 SQL identity 및 대상 DB와 일치하도록 구현한다.
- Lombok @Getter, @Setter, @NoArgsConstructor를 기본으로 사용한다.
- Service에서 필요한 상태를 Setter로 변경할 수 있다.
- protected 기본 생성자 및 상태 변경 전용 메서드를 강제하지 않는다.
- @Builder를 기본 규칙으로 강제하지 않는다.
- Entity 전체에 @Data를 일괄 적용하지 않는다.
- @ToString 사용 시 비밀번호, 민감정보 및 연관관계 출력에 주의한다.
- BaseEntity 및 Entity 상속을 임의로 도입하지 않는다.

### 9.2 컬럼 매핑

- DB 컬럼명 및 Java 필드명을 명확하게 구분한다.
- 컬럼 길이, 필수 여부, 정밀도 및 상태값은 실제 SQL과 일치시킨다.
- DB DEFAULT가 JPA의 null INSERT에 그대로 적용된다고 가정하지 않는다.
- 기본 상태값, 권한, 생성 및 수정 시각은 서버 측에서도 일관성을 보장한다.
- H2에서 조건부 유일성을 구현하기 위한 보조 계산 컬럼은 Entity에 매핑하지 않는다.

현재 Naming Strategy는 PhysicalNamingStrategyStandardImpl이다.

camelCase Java 필드가 자동으로 snake_case DB 컬럼으로 변환된다고 가정하지 않는다.

### 9.3 FK 및 연관관계

- DB의 FK 제약과 Java의 객체 참조를 구분한다.
- FK 컬럼을 Long 필드로 관리하는 경우에도 DB FK 관계는 유지된다.
- 실제 객체 참조가 필요할 경우 JPA 연관관계를 검토한다.
- 모든 FK를 단순 Long으로 처리하도록 일괄 강제하지 않는다.
- 모든 FK에 @ManyToOne 등의 연관관계를 일괄 적용하지 않는다.
- 양방향 연관관계를 기본으로 강제하지 않는다.
- fetch, cascade, 연관관계 편의 메서드는 실제 요구에 맞춰 결정한다.
- 무분별한 CascadeType.ALL 및 물리 삭제 전파를 피한다.
- 순환 참조, 불필요한 데이터 조회 및 N+1 문제를 검토한다.

### 9.4 데이터 타입

| 데이터 | 개발 기준 |
|---|---|
| DB 식별자 | NUMBER(18,0) |
| Java 식별자 | Long |
| JSON 식별자 | 양의 십진 문자열 |
| 금액 | 원화 정수 |
| DB 금액 | NUMBER(12,0) |
| DB 시각 | TIMESTAMP(6) |
| 업무 기준 시각 | UTC |
| 화면 표시 시간대 | Asia/Seoul |

- 금액은 DB 범위와 정밀도를 검증한다.
- Java의 구체적인 금액 타입은 기능 구현 시 확정한다.
- Java 시간 타입 및 직렬화 방식은 구현 시 확인한다.
- Enum 표현 방식과 선언 위치는 해당 기능 구현 시 확정한다.
- DB 상태 CHECK 제약과 Java 상태값을 일치시킨다.
- React 시연 화면에서 사용한 한글 상태 문자열을 DB 상태값으로 그대로 저장하지 않는다.

### 9.5 버전 및 동시성 제어

2026-12-14 결정사항을 유지한다.

- SessionSeat에 @Version을 추가하지 않는다.
- TransferListing에 @Version을 추가하지 않는다.
- 해당 업무는 비관적 잠금을 사용한다.
- code_version 및 policy_version은 유지한다.
- 업무상 버전 컬럼을 JPA 낙관적 잠금 버전과 혼동하지 않는다.
- 다른 Entity에도 사용자와 협의 없이 @Version 컬럼을 임의로 추가하지 않는다.

## 10. Repository 작성 규칙

### 10.1 기본 구조

```java
public interface MemberRepository
        extends JpaRepository<Member, Long> {

}
```

- Spring Data JPA의 JpaRepository를 사용한다.
- Repository는 인터페이스로 작성한다.
- 기본 CRUD 메서드를 우선 활용한다.
- 추가 조회는 Entity 필드명을 기반으로 파생 쿼리 메서드를 사용한다.
- 중복 여부 확인에는 필요에 따라 existsBy 계열 메서드를 사용한다.
- Optional을 사용하는 경우 조회 결과가 없는 상황까지 고려한다.
- 별도 Repository 구현체를 미리 생성하지 않는다.
- 직접 SQL 및 JdbcTemplate 기반 업무 접근을 임의로 추가하지 않는다.
- 업무 데이터 접근은 JpaRepository 기본 메서드와 메서드명 기반 파생 쿼리만 사용한다. @Query, JPQL, Native SQL, 직접 작성한 Fetch Join 및 QueryDSL은 사용하지 않는다.
- QueryDSL을 임의로 도입하지 않는다.

### 10.2 비관적 잠금

좌석 선점 및 양도 매물 거래에는 다음 방식을 사용한다.

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
```

- Service의 트랜잭션 안에서 잠금 조회를 수행한다.
- 잠금 조회 후 현재 업무 상태와 권한을 다시 확인한다.
- 여러 좌석을 잠글 때 session_seat_id 오름차순으로 처리한다.
- 동일 타입의 여러 대상은 PK 오름차순을 기본으로 검토한다.
- 서로 다른 업무 객체의 공통 잠금 순서는 실제 거래 구현 시 확정한다.
- 사용자 결제 화면 체류 시간 동안 DB 잠금을 유지하지 않는다.
- H2 잠금 검증 결과를 Oracle 잠금 검증 결과로 대체하지 않는다.

## 11. Service 작성 규칙

### 11.1 기본 구조

```java
@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
}
```

- @Service를 사용한 구체 클래스로 작성한다.
- Service 인터페이스 및 ServiceImpl 구조를 기본으로 도입하지 않는다.
- @RequiredArgsConstructor와 private final 필드를 사용하여 생성자 주입한다.
- 업무 규칙 및 데이터 검증을 담당한다.
- DTO와 Entity 간 변환을 직접 처리한다.
- 별도의 Mapper 계층을 임의로 추가하지 않는다.
- 데이터 소유권, 권한, 회원 상태, 업무 상태, 금액 및 처리 가능 여부를 검증한다.
- 클라이언트가 전달한 사용자 ID 및 상태값을 그대로 신뢰하지 않는다.
- 사용자 인증 정보는 서버가 확인한 인증 주체를 기준으로 한다.

### 11.2 트랜잭션

조회 업무는 다음 방식을 기본으로 한다.

```java
@Transactional(readOnly = true)
```

등록, 수정, 삭제 및 업무 상태 변경은 다음 방식을 기본으로 한다.

```java
@Transactional
```

- Service에서 트랜잭션 경계를 관리한다.
- 기본 전파 방식과 롤백 규칙을 우선 사용한다.
- 실제 예외 유형에 따라 롤백 여부를 검토한다.
- 같은 클래스 내부 메서드 호출에서 프록시 기반 트랜잭션이 별도로 적용된다고 가정하지 않는다.
- 여러 테이블에 걸친 거래 처리는 필요한 범위에서 원자성을 보장한다.
- 일부 처리에 실패한 경우 관련 상태가 불일치하지 않도록 한다.
- 외부 호출이나 사용자 입력 대기를 불필요하게 DB 트랜잭션 안에 유지하지 않는다.

### 11.3 멱등성 및 중복 거래 방지

- 좌석 선점, 결제, 양도 구매, 양도 결제 및 취소 등 중복 위험이 있는 업무에서 멱등성을 검토한다.
- 동일 업무 재시도는 동일 멱등 키를 사용하도록 설계한다.
- 처리 주체, 요청 내용, 기존 거래 상태 및 DB 제약을 함께 확인한다.
- 중복 요청은 기존 결과 반환 또는 중복 거부 방식으로 처리한다.
- 단순 화면 버튼 비활성화만으로 중복 거래가 방지된다고 가정하지 않는다.
- 처리 완료 후 응답 유실 및 네트워크 재시도 상황을 고려한다.

### 11.4 자동 만료 및 스케줄링

- 자동 실행 기능은 담당 Service의 메서드에 @Scheduled를 적용하는 방식을 우선한다.
- 별도의 scheduler 패키지, Scheduler 클래스 및 SchedulingConfig를 미리 생성하지 않는다.
- 활성화 설정은 실제 기능을 구현할 때 기존 시작 클래스 등에 최소한으로 적용한다.
- UTC 기준 현재 시각 및 업무 상태를 다시 확인한다.
- 이미 완료된 거래를 만료 처리하지 않는다.
- 스케줄링과 트랜잭션의 적용 경계를 함께 검토한다.
- 선점 만료 시간, 양도 마감 시각 및 실행 주기는 실제 구현 단계에서 확정한다.
- 전일 23:30 등 과거 논의 수치를 운영 확정값으로 사용하지 않는다.

## 12. DTO 작성 규칙

### 12.1 기본 작성 방식

```java
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MemberDTO {

}
```

- 클래스명은 MemberDTO와 같이 DTO 접미사를 대문자로 작성한다.
- Lombok 어노테이션을 사용한다.
- 수동 Getter, Setter 작성을 기본으로 하지 않는다.
- 필드는 private camelCase 방식으로 작성한다.
- 테이블별 기본 DTO를 우선 사용한다. 조회 응답은 관련 DTO를 조합할 수 있다. 예를 들어 PerformanceDTO에 VenueDTO와 회차 DTO 목록을 포함한다.
- 요청과 응답 필드 및 노출 범위가 동일한 경우 DTO를 공유할 수 있다.
- 모든 CRUD 기능에 InsertDTO, UpdateDTO, ListDTO, DetailDTO를 기계적으로 생성하지 않는다.
- 민감정보, 인증정보 및 데이터 노출 범위가 다른 경우 필요한 DTO를 분리한다.
- DTO 상속 및 별도 공통 BaseDTO를 임의로 도입하지 않는다.
- Entity를 API 응답으로 직접 반환하지 않는다.

### 12.2 입력값 및 응답 데이터

- React에서 필수값, 형식, 길이 및 기본 범위를 우선 검사한다.
- DTO에 필드 계약에 맞는 @NotBlank, @Size 등 기본 제약을 선언하고 RestController에서 @Valid로 적용한다. 같은 DTO에서 요청별로 검증 그룹을 지정해야 하면 @Validated를 사용할 수 있다.
- Service는 이미 검증된 입력 형식을 반복 검사하지 않는다. 업무상 허용 범위, 권한, 상태, 중복 및 무결성을 검증하며 필요한 경우 toDTO(), toEntity()를 재사용한다.
- React 검증을 우회한 직접 API 요청에도 데이터 무결성을 유지해야 한다.
- DB 제약을 최종적인 데이터 무결성 방어 수단으로 함께 활용한다.
- 비밀번호 원문 및 비밀번호 해시를 응답 DTO에 포함하지 않는다.
- 일반 회원 요청에서 role, status 등 서버 관리 필드의 임의 변경을 허용하지 않는다.
- 내부 식별자는 Long을 사용하고 API 응답 식별자는 양의 십진 문자열로 전달한다.
- Java Long을 선언한 것만으로 JSON 문자열 계약을 충족한다고 가정하지 않는다.
- 실제 변환 및 직렬화 방식은 구현 단계에서 검토한다.

### 12.3 구현 결정 기록 — 13회차 회원 가입·수정 검증 (2026-12-16)

- 요구사항과 선택 이유: 직접 API를 호출해도 가입 시 아이디와 비밀번호가 필수여야 한다. 수정 시에는 두 필드를 생략할 수 있다. 공통 입력이 많은 MemberDTO를 유지하고 Controller에 조건문을 반복하지 않도록 검증 그룹을 선택했다. DTO 분리도 가능하지만 이번 차이는 필수 여부만으로 표현할 수 있었다.
- 적용 위치: MemberDTO.Signup은 Default를 상속한다. MemberRestController의 POST /api/members는 @Validated(MemberDTO.Signup.class)로 가입 전용 @NotBlank와 이름·이메일·전화번호 등 기본 제약을 함께 적용한다. PUT /api/members/me는 @Valid로 기본 제약만 적용한다. 수정 대상은 Principal로 결정한다.
- 비밀번호 기준: @Size(min = 8, max = 24)는 UTF-16 코드 단위 수를 센다. 기존 최소 8을 유지하고, UTF-8 인코딩 시 코드 단위당 최대 3바이트이므로 24 × 3 = 72바이트 안에 들도록 상한을 정했다. 영문도 24로 제한되며 일부 이모지는 2단위로 센다. 이 기준은 가입·변경에 적용하고 기존 회원 로그인에는 적용하지 않는다.
- 선택 입력 처리: @Size와 @Pattern은 null을 허용한다. @Pattern은 길이만 통과하는 공백 전용 비밀번호를 거부한다. MemberInsert.jsx의 공용 입력란, memberValidation.js, memberApi.js에서 같은 기준을 반영한다. 수정 화면에서 빈 비밀번호는 요청에서 제외하며 MemberService는 기존 해시를 유지한다. API에 빈 문자열을 명시하면 길이 검증에서 거부한다.
- 검증 기준: 가입 시 아이디·비밀번호 또는 공통 필드 누락, 비밀번호 빈 문자열·공백 8개·길이 7·25는 HTTP 400을 기대한다. 다른 필드가 유효하면 길이 8·24와 한글 24자를 허용한다. 수정 시 비밀번호 생략·null은 기존 해시를 유지한다. 22.3절의 통합 검증 보고만으로 모든 경계값의 개별 실행을 단정하지 않는다.

## 13. Controller 및 API 작성 규칙

### 13.1 화면 Controller

```java
@Controller
public class MemberReactController {

    @GetMapping({"/login", "/signup", "/member", "/member/edit", "/member/delete"})
    public String memberView() {
        return "member/member_axiosreact";
    }
}
```

- 최초 진입·직접 URL 접근·새로고침을 처리한다. 같은 업무별 HTML을 반환하는 URL은 하나의 @GetMapping 메서드로 묶는다.
- 반환 View 이름은 {domain}/{domain}_axiosreact 형식이며 확장자를 붙이지 않는다. 메인은 GET /에서 main/main_axiosreact를 반환한다.
- 위 회원 화면 메서드에서는 회원 조회나 Model 바인딩을 수행하지 않는다. 화면 URL을 묶어도 RestController의 기능별 메서드와 SecurityConfig의 경로별 접근 규칙은 유지한다.
- 실제 화면 구성은 React JSX에서 담당한다.
- 화면에서 직접 SQL 및 Repository를 호출하지 않는다.
- 업무 데이터는 REST API를 통해 조회하고 처리한다.

### 13.2 REST Controller

```java
@RestController
@RequiredArgsConstructor
public class MemberRestController {

    private final MemberService memberService;
}
```

- /api 아래에서 업무 데이터 요청을 처리한다.
- 요청 데이터를 DTO 등 적절한 방식으로 수신한다.
- 담당 Service를 호출한다.
- Service의 처리 결과를 응답으로 반환한다.
- 업무 규칙 및 트랜잭션을 Controller에 집중시키지 않는다.
- @RequestBody, @PathVariable, @RequestParam은 요청 계약에 맞게 사용한다.
- HTTP Method, URL, 상태 코드는 기능 구현 단계에서 구체적으로 확정한다.
- 기존 설계서의 API 경로는 참고하되 최신 확정 내용을 우선한다.

### 13.3 성공 및 오류 응답

2026-12-15 인계사항을 기준으로 다음 규칙을 적용한다.

- 성공 응답은 필요한 DTO 또는 실제 업무 결과를 반환한다.
- 별도 공통 성공 응답 wrapper를 강제하지 않는다.
- ResponseEntity의 일괄 사용 또는 일괄 금지를 확정하지 않는다.
- Java 및 Spring의 기본 예외 처리 방식을 우선한다.
- 표준 HTTP 상태 코드를 활용한다.
- React에서 사용자에게 필요한 실패 안내를 제공한다.
- 별도 공통 오류 전용 패키지 및 오류 페이지를 사전 생성하지 않는다.
- 커스텀 공통 오류 응답 클래스를 강제하지 않는다.
- 기존 설계서의 code, message, traceId, fieldErrors 고정 오류 응답 계약은 초기 구현에서 제외한다.
- 공통 오류 계약을 제외하더라도 인증 실패, 권한 부족, 중복, 상태 충돌 및 잘못된 요청 처리는 유지한다.
- 내부 예외 정보, 비밀번호, SQL 상세 및 민감정보를 사용자에게 노출하지 않는다.

## 14. Spring Security 및 회원 인증

### 14.1 인증 방식

- 실제 서비스 로그인은 서버 세션 기반 인증을 사용한다.
- Bearer JWT를 사용하지 않는다.
- Git 인증 토큰을 서비스 로그인에 사용하지 않는다.
- 회원 ID 및 비밀번호를 검증한 후 인증된 사용자 세션을 관리한다.
- 로그아웃 시 인증 상태 및 세션을 종료한다.
- 로그인 사용자 정보는 서버가 확인한 인증 주체에서 얻는다.
- 클라이언트가 전달한 memberId를 로그인 사용자로 간주하지 않는다.
- 비밀번호는 PasswordEncoder를 이용하여 안전한 단방향 해시로 저장한다.
- 회원가입·비밀번호 변경과 로그인은 SecurityConfig에 등록한 BCryptPasswordEncoder 공통 Bean을 사용한다.

### 14.2 역할 및 상태

회원 역할은 현재 DB 제약을 따른다.

```text
USER
ORGANIZER
ADMIN
```

회원 상태는 다음과 같다.

```text
ACTIVE
WITHDRAWN
```

- 일반 회원가입의 역할은 서버에서 USER로 지정한다.
- 회원가입 시 임의의 관리자 및 주최자 권한 획득을 허용하지 않는다.
- 탈퇴 회원의 로그인과 서비스 접근을 제한한다.
- 회원 제재 유형, 적용 기간 및 해제 여부를 확인한다.
- 운영 기능은 역할과 담당 공연 범위를 함께 확인한다.
- 입장 처리는 담당 주최자(ORGANIZER)만 수행하고 관리자는 현황만 조회한다.
- 별도의 ENTRY 역할을 임의로 추가하지 않는다.

### 14.3 SecurityConfig

현재 위치는 다음과 같다.

```text
com.security.config.SecurityConfig
```

Spring Boot 기본 컴포넌트 스캔 범위 밖에 있으므로 시작 클래스에서 명시적으로 등록한다.

```java
@Import(SecurityConfig.class)
```

현재 SecurityFilterChain은 @Profile("h2")에 적용된다.

- MemberService가 UserDetailsService를 구현해 DB 회원을 조회한다. ACTIVE가 아닌 계정의 로그인을 제한한다. 본인 API는 Principal의 로그인 아이디로 처리한다.
- 기본 공개 화면은 /, /login, /signup이며 /react/** 정적 리소스를 허용한다. 가입 POST /api/members, CSRF 조회 GET /api/members/csrf, 가입용 중복확인 GET 두 개(16.4절)를 공개한다.
- 14회차에는 GET /performances 및 /performances/{performanceId}와 17.1절의 공연 조회 GET 5종을 비회원에게 공개했다. PerformanceReactController.performanceView()는 두 화면 경로를 하나의 @GetMapping으로 묶어 performance/performance_axiosreact를 반환한다. 향후 쓰기 요청까지 일괄 공개하지 않는다.
- formLogin은 POST /api/members/login에서 loginId와 password를 받고 성공 시 204, 실패 시 401을 반환한다. POST /api/members/logout은 세션을 무효화하고 JSESSIONID 쿠키를 삭제한 후 204를 반환한다.
- GET·PUT /api/members/me 및 GET /api/members/me/check-email은 인증이 필요하다. DELETE /api/members/me는 USER 권한과 서버의 탈퇴 제한 검사를 통과해야 한다.
- /admin/**, /api/admin/**, H2 Console은 ADMIN으로 제한한다. H2 Console은 CSRF 검사에서 제외하고 frameOptions.sameOrigin()을 적용한다. 나머지 요청은 기본적으로 인증을 요구하며 /api/** 미인증 진입점은 401로 설정한다.
- 후속 업무의 공개 경로, 별도 출처 통신 시 CORS, Oracle 프로필의 보안 설정은 해당 환경에서 따로 검토한다.

H2 Console 설정을 운영환경의 기본 보안 정책으로 사용하지 않는다.

## 15. 환경설정 관리

### 15.1 설정 파일

```text
application.properties
application-h2.yml
application-oracle.yml
application-local.properties
```

- application.properties는 공통 환경설정을 담당한다.
- application-h2.yml은 H2 개발환경 설정을 담당한다.
- application-oracle.yml은 Oracle 환경 설정을 담당한다.
- application-local.properties는 필요한 개인 설정을 관리한다.
- 공통 설정에서 active profile을 강제하지 않는다.
- 기본 프로필은 h2를 사용한다.
- Oracle은 실행 옵션 또는 환경변수를 통해 명시적으로 활성화한다.
- 비밀번호 및 민감정보를 Git 추적 파일에 작성하지 않는다.

### 15.2 현재 공통 설정

- 애플리케이션 이름 stageLink
- 기본 서버 포트 8080
- Context Path /
- 개발환경 Thymeleaf Cache 비활성화
- UTF-8 인코딩
- spring.profiles.default=h2
- spring.jpa.hibernate.ddl-auto=none
- PhysicalNamingStrategyStandardImpl
- 세션 기본 제한시간 30분
- HttpOnly 쿠키 사용
- SameSite Lax
- 쿠키 기반 세션 추적

설정 변경 전 현재 실제 파일과 최신 사용자 결정을 확인한다.

### 15.3 OSIV 및 시간대

- spring.jpa.open-in-view=false 적용을 검토하고 실제 적용 시 검증한다.
- JDBC UTC 시간대 설정은 실제 시간 타입 및 DB 처리 방식과 함께 확정한다.
- 업무 시각은 UTC 기준을 유지한다.
- 화면 표시 시간대는 Asia/Seoul이다.
- Oracle TIMESTAMP(6)과 Java 시간 타입 간 저장 및 조회 결과를 후속 검증한다.
- 아직 설정되지 않은 항목을 이미 적용된 것으로 설명하지 않는다.

### 15.4 로그 설정

10회차부터 회원 데이터 보호를 위해 다음 설정을 적용한다.

```properties
logging.level.org.springframework.web=INFO
logging.level.org.springframework.jdbc.core=INFO
logging.level.org.hibernate.SQL=INFO
logging.level.org.hibernate.orm.jdbc.bind=OFF
```

- 위 설정은 운영환경 확정값이 아니다.
- 향후 개발 및 운영 프로필의 로그 수준을 구분한다.
- 운영환경에는 불필요한 DEBUG 및 TRACE 로그를 유지하지 않는다.
- 실제 회원가입 및 인증 데이터를 처리하기 전에 민감정보 노출 가능성을 확인한다.
- 비밀번호 및 해시, 개인정보, 인증 토큰이 바인딩 로그에 남지 않도록 필요한 로그를 제한한다.

## 16. 데이터베이스 설계 및 관리

### 16.1 개발 및 연동 방식

- 초기 개발 및 기능 검증은 H2 Database를 사용한다.
- 현재 H2는 Oracle 호환 모드를 사용한다.
- Oracle Database 26ai는 후속 연동 대상으로 관리한다.
- Oracle DDL은 사용자가 준비한 후 실제 연결 및 검증을 진행한다.
- Hibernate의 자동 스키마 생성 및 갱신을 사용하지 않는다.
- ddl-auto=none을 유지한다.
- validate 사용 여부는 실제 Entity 및 DB 연동 단계에서 검토한다.
- H2 성공을 Oracle 전용 기능 검증으로 대체하지 않는다.

### 16.2 H2 초기화 파일

```text
src/main/resources/schema-h2.sql
src/main/resources/data-h2.sql
```

- 스키마와 초기 데이터를 위 파일에서 관리한다.
- FK 부모 테이블 생성 및 데이터 삽입 순서를 유지한다.
- H2 SQL 초기화와 Hibernate 자동 생성을 혼용하지 않는다.
- 데이터베이스 설계 변경 시 실제 SQL, Entity, Service 및 DTO 영향을 함께 확인한다.
- Oracle 업무 컬럼에 H2 전용 보조 계산 컬럼을 포함하지 않는다.

### 16.3 H2 스키마 및 14회차 초기 데이터 기준

| 항목 | 개수 |
|---|---:|
| 전체 테이블 | 41 |
| 초기 핵심 업무 테이블 | 29 |
| 후속 업무 테이블 | 12 |
| 업무 컬럼 | 383 |
| H2 보조 계산 컬럼 | 8 |
| 전체 물리 컬럼 | 391 |
| PK | 41 |
| FK | 74 |
| UNIQUE 제약 | 42 |
| CHECK 제약 | 115 |
| 조건부 유일 인덱스 | 8 |
| 14회차 공연 카테고리 | 7 |
| 14회차 공연 | 336 |
| 초기 회원 데이터 | 6 |

스키마 수치는 2026-12-15 기준이며, 14회차에는 스키마 변경 없이 data-h2.sql을 확장했다. 초기 129건은 확장 전 기록이다.

- 기존 공연 20건에 지역 투어 및 축제 입장권 등 316건을 추가했다. 장르별 48건에는 같은 작품의 지역·차수별 항목이 포함된다. 공연장 81곳과 회차 688건은 초기화 SQL 기준 예상 수량이다.
- 19회차에 H2 2.5.252를 적용했다. 기존 거래용 회차 1·2를 보존하고 추가 공연의 좌석·등급·가격을 연결했다.
- 추가 일정은 H2 초기화 시점의 한국 날짜 기준 과거 14일~미래 90일로 분산한다. 첫 회차 36~44일 전 일괄 오픈하며 예매 가능·오픈 예정·종료 비율은 약 70·20·10% 목표다. 운영 정책이나 실측값으로 간주하지 않는다.

- 신규 Identity 시작값은 10000이다.
- 기존 시드 식별자는 10000 미만으로 관리한다.
- H2 조건부 유일성은 INVISIBLE 계산 컬럼 및 유일 인덱스로 구현한다.
- 8개 보조 계산 컬럼은 업무 Entity와 DTO 필드에서 제외한다.
- 조건부 유일성, 복합 FK, NULL 및 XOR 조건, 금액 범위를 유지한다.
- 전체 초기화 성공과 모든 업무 제약 검증 완료를 구분한다.
- 향후 SQL 변경 시 수치를 다시 확인한다.

### 16.4 회원 데이터 무결성

- login_id 및 email의 UNIQUE 제약을 유지한다.
- 13회차 회원 중복확인 결정(2026-12-16): 가입 시 아이디·이메일, 수정 시 바뀐 이메일만 화면에서 확인한다. 기존 이메일은 확인을 생략하고 수정용 조회는 Principal의 로그인 아이디를 제외한다. 입력 변경 시 이전 결과와 지연 응답은 무효다.
- GET /api/members/check-login-id 및 GET /api/members/check-email은 공개, GET /api/members/me/check-email은 인증 전용이다. 읽기 전용 파생 쿼리로 사용 가능 여부만 반환한다(true 가능, false 중복). 공개 조회로 계정 존재가 드러나므로 운영 전 요청 빈도 제한과 이상 요청 감시, URL 쿼리의 이메일·아이디 로그 마스킹을 적용한다.
- 중복확인은 사용자 편의 기능이며 저장을 보장하지 않는다. 가입·수정 Service에 별도 중복 조회를 넣지 않고 동시 요청의 최종 무결성은 DB UNIQUE 제약과 트랜잭션으로 보장한다. HTTP 500을 중복으로 단정하지 않는다.
- 검증 시 중복·사용 가능·잘못된 형식·본인 이메일·변경 후 재확인·동시 저장을 구분한다. 기존 H2 중복 방어와 롤백은 사용자 확인 완료, 이번 신규 API 및 화면은 별도 실행 검증 대상이다.
- 마이페이지 첫 화면에는 로그인 아이디, 연락처, 권한, 내부 운영 정보를 직접 표시하지 않는다. 개인정보 확인과 변경은 인증된 회원정보 수정 화면에서 처리한다.
- password_hash에는 비밀번호 해시만 저장한다.
- role 및 status 기본값은 서버에서 관리한다.
- 회원탈퇴는 기존 업무 데이터 및 FK 관계를 보존하도록 설계한다.
- 탈퇴 상태와 withdrawn_at의 CHECK 조건을 준수한다.
- 탈퇴 후 아이디 및 이메일 재사용 여부는 실제 정책 확정 후 구현한다.
- React 시연 화면의 탈퇴 처리 방식을 운영 정책으로 확정하지 않는다.

## 17. 핵심 거래 업무 규칙

### 17.1 공연 및 회차 조회

- PerformanceRestController의 기본 경로는 /api/performances다. 아래 5개 GET 매핑은 PerformanceService의 읽기 전용 트랜잭션에서 처리한다.

| 기본 경로 뒤에 붙는 경로 | 조회 기준 |
|---|---|
| /categories | ACTIVE 카테고리를 sortOrder, categoryId 순으로 조회 |
| 없음 | PUBLISHED 공연 전체를 performanceId 오름차순으로 조회 |
| /{performanceId} | 공개 공연 상세와 공연장·회차 정보 |
| /{performanceId}/venue | 공개 공연의 공연장 |
| /{performanceId}/sessions | 공개 공연의 DRAFT 제외 회차를 startsAt 순으로 조회 |

- 목록과 상세는 공연장·회차를 포함한다. 상세·공연장·회차 요청에서 공연이 없거나 미공개이면 404로 처리한다. 공개 여부와 판매 가능 여부는 별도다. 종료·중지 회차도 조회될 수 있다.
- 식별자는 십진 문자열, 시각은 UTC ISO 8601 문자열로 반환한다. React에서 Asia/Seoul로 표시한다. 화면 예매 가능 표시는 OPEN 상태와 예매 시작 이상·마감 미만을 기준으로 하며 실제 거래 시 서버가 다시 판단한다.
- 현재 목록은 전체 조회 방식이다. 공연마다 findSessions()를 호출하므로 데이터 증가 시 반복 조회 횟수를 확인한다. 필요하면 파생 쿼리의 In 조건과 Service에서의 그룹화를 우선 검토한다.

### 17.1.1 후속 조회 및 거래 검토
- 공연 회차별 가격, 좌석 등급 및 할인 조건을 확인한다.
- 좌석 상태는 서버에서 조회한다.
- 서버 기준 시각이 필요한 응답에는 serverNow를 포함하는 기존 설계를 검토한다.
- 페이지 크기 및 조회 범위를 검증한다.

### 17.2 좌석 선점 및 예매

- 실제 로그인 회원을 기준으로 처리한다.
- 회원 상태 및 예매 제한 여부를 확인한다.
- 동일 회차의 1~2석을 대상으로 한다.
- 동일 좌석 ID 중복 요청을 거부한다.
- 회원별 매수 제한을 검증한다.
- 여러 좌석은 전부 확보하거나 전부 롤백한다.
- 좌석은 PESSIMISTIC_WRITE로 조회한다.
- 여러 좌석은 session_seat_id 오름차순으로 잠근다.
- 동일 회원 매수 제한 경합도 함께 검토한다.
- 좌석 선점 시 AVAILABLE에서 HELD로 변경한다.
- 예매 및 예매 상세는 PENDING 상태로 관리한다.
- 선점 만료 여부는 서버 시각으로 판단한다.
- 선점 만료 시 해당 예매의 유효한 HELD 좌석만 AVAILABLE로 복구한다.
- 이미 결제된 예매 및 다른 선점에 속한 좌석을 해제하지 않는다.
- 결제 화면 체류 시간 동안 DB 잠금을 유지하지 않는다.
- 실제 선점 시간은 해당 기능 구현 시 확정한다.

### 17.3 모의 결제 및 티켓 발급

- 실제 PG 연동은 초기 개발 범위에서 제외한다.
- 서버가 계산한 금액을 기준으로 한다.
- 클라이언트가 전달한 금액과 서버 계산 금액을 대조한다.
- 결제 직전에 예매 상태, 소유권, 만료 여부 및 좌석 상태를 재검증한다.
- 모의 결제 승인, 예매 확정, 좌석 판매 및 티켓 발급을 원자적으로 처리한다.
- 좌석별 예매 상세에 대응하는 티켓을 개별 발급한다.
- 결제 승인 후 예매는 CONFIRMED, 상세는 VALID, 좌석은 SOLD로 변경한다.
- 티켓 및 입장 코드는 ACTIVE 상태로 발급한다.
- 결제 실패 시 티켓을 발급하지 않는다.
- 중복 결제와 중복 티켓 발급을 방지한다.
- 결제 승인과 선점 만료의 경합을 검토한다.
- 응답 유실 후 재시도 시 중복 처리를 방지한다.

### 17.4 티켓 및 입장 코드

- 티켓은 예매 상세별로 관리한다.
- 티켓 현재 소유자와 최초 예매자를 구분한다.
- 입장 코드는 현재 소유자에게만 제공한다.
- 기존 코드를 폐기하고 새 코드를 발급하는 경우 버전을 관리한다.
- QR 토큰 포맷, 해시 또는 HMAC, 키 ID 및 교체 정책은 구현 단계에서 확정한다.
- 입장 코드 원문을 로그에 남기지 않는다.
- 실제 운영 코드에 React 시연용 입장 코드 생성 방식을 사용하지 않는다.

### 17.5 입장 처리

- 입장 담당자의 인증과 권한을 검증한다.
- 담당 공연 및 회차 범위를 확인한다.
- 해당 티켓의 상태와 입장 코드의 유효성을 함께 확인한다.
- 양도 진행 중, 사용 완료, 취소 또는 폐기된 티켓의 입장을 거부한다.
- 유효한 입장 처리 시 티켓과 입장 코드를 함께 USED로 변경한다.
- 중복 입장 및 동일 코드 재사용을 방지한다.
- 여러 장의 티켓 중 한 장을 사용하더라도 다른 티켓의 상태를 유지한다.
- 입장 처리만으로 원예매 전체의 상태를 임의로 변경하지 않는다.

### 17.6 공식 티켓 양도

- 티켓별 현재 소유권을 검증한다.
- 양도 가능 기간, 횟수, 가격 상한 및 주최자 정책을 확인한다.
- PUBLIC 및 DESIGNATED 방식을 구분한다.
- 동일 티켓의 중복 매물 등록을 방지한다.
- 자기 자신의 매물을 구매하거나 자신을 지정하는 요청을 방지한다.
- 양도 게시 시 해당 티켓을 LOCKED 상태로 변경한다.
- 양도 주문 생성 시점은 2026-12-18 사용자 확정 사항이다. 공개·지정 양도 모두 21회차에 매물(transfer_listing)을 등록하고 해당 티켓을 잠근다.
- PUBLIC은 21회차에 OPEN 매물만 등록한다. 22회차에 구매자가 구매를 신청하면 매물을 잠금 조회하고 상태를 재검증한 뒤 양도 주문(transfer_order)을 생성한다.
- DESIGNATED는 21회차에 매물 등록과 같은 트랜잭션에서 지정 회원을 buyer_id로 하는 PENDING_ACCEPTANCE 주문을 생성한다. A12 등록 응답에 해당 transferOrderId를 반환한다. 주문 생성은 수락이나 결제 동의를 의미하지 않는다. 22회차 수락·거절(A26)은 기존 주문을 사용하고 주문을 다시 생성하지 않는다.
- 지정 양도는 지정된 회원만 수락 또는 거절할 수 있다.
- 공개 구매 접수 시 매물을 비관적 잠금으로 조회하고 상태를 재검증한다.
- 결제 대기 거래에 다른 구매자가 접근하지 못하도록 한다.
- 등록 철회 및 만료 시 현재 거래에 의해 잠긴 티켓만 복구한다.
- 지정 양도 거절 시 주문은 DECLINED, 매물은 CANCELLED로 전환하고 해당 티켓 잠금을 해제한다.
- 양도 결제 대기는 기본 10분이다. 매물 마감과 주문 결제 기한을 구분한다. 승인 여부가 불명확한 거래는 시간 경과만으로 잠금을 해제하지 않는다.

양도 거래 금액 처리 기준은 다음과 같다.

- 티켓당 양도 완료는 1회만 허용한다. 양수인의 재양도를 금지한다. 실구매가는 예매 상세별 face_amount - discount_amount이며 예매 수수료는 제외한다.
- 일반 양도는 실구매가가 기본값이자 상한이다. 판매자는 정책 허용 범위에서 할인하거나 무료로 등록할 수 있다. 지정 양도 금액은 반드시 실구매가와 일치해야 한다.
- 신규 거래의 구매자 수수료는 양도액의 10%(부가세 포함, 원 미만 버림)이며 판매자 수수료와 재발급 비용은 0원이다. 기존 거래 금액 기록은 유지한다.
- 매물 만료만으로 원예매를 자동 취소하거나 환불하지 않는다.
- 양도가와 구매자 수수료 및 재발급 비용 등을 포함한 총액을 기준으로 판단한다.
- 총액이 0원이면 결제 행 없이 담당 Service에서 권리 이전을 수행한다.
- 총액이 0원보다 크면 모의 결제를 진행한다.
- 무료 양도는 모든 수수료가 0원이며 결제·정산 행을 생성하지 않는다.

**양도대금 지급 및 공연 취소 정책 (2026-12-19 사용자 결정)**

- 양도 주문 PAID는 구매대금 처리가 끝난 단계다. 소유권과 입장 코드 이전, 이력 저장 및 주문 COMPLETED 전환이 함께 커밋되면 양수인이 새 소유자가 된다. 이때 판매대금을 즉시 지급한다. 공연 종료 후 24시간이나 다음 영업일까지 기다리지 않는다.
- 유료 건은 완료 시각(UTC)을 settlement.payable_at에 기록하고 판매자 몫을 PENDING으로 확정한다. 지급 연동 시 커밋 직후 자동 요청하고 실제 지급 성공 확인 시에만 settlement를 PAID로 바꾸고 paid_at을 기록한다. 입금 지연·응답 유실 시 소유권을 되돌리지 않고 주문별 지급 결과를 조회해 중복 송금을 막는다. 위험 건만 사유를 기록하고 HELD로 보류한다.
- 무료·유료 모두 매물 등록 전 본인 명의 VERIFIED 정산 계좌가 필요하다. 미등록 시 안내 후 계좌 관리로 연결하고 서버에서도 등록을 차단한다.
- settlement_account는 회원별 계좌 인증 상태를 저장한다. settlement.settlement_account_id로 지급 대상 계좌를 연결하고 기존 정산의 참조를 보존한다.
- H2에서는 MockPayoutGateway로 계좌 인증과 지급을 모의 처리한다. 거래 완료 시 지급 대상이 되며 공연 종료 후 24시간을 기다리지 않는다. 실제 인증·송금 업체와 운영 연동 방식은 미확정이다.
- 양도 완료 후 주최자가 공연을 취소하거나 일정을 변경하면 안내 후 티켓별 최종 소유자에게 마지막 거래에서 실제 낸 양도액과 구매자 수수료를 전액 환불한다. 무료 취득이면 해당 거래 환불액은 0원이다. 이전 판매자의 정산금은 유지하고 회수·차액 보전·원예매 중복 환불은 하지 않는다. 주최자와의 차액 정산은 별도 검토한다.
- 예시로 15만 원에 산 티켓을 13만 원에 양도하면 판매자는 13만 원을 받는다. 공연 취소 시 양수인에게만 14만 3천 원을 환불한다.

**회원 알림과 거래 메일 (코드 작성, 실발송 검증 필요)**

- com.stagelink.api.notification 패키지로 분리한다. entity/Notification, dto/NotificationDTO, repository/NotificationRepository, service/NotificationService(회원 알림 저장·조회), service/MailService(메일 구성·전송)를 둔다.
- notice는 전체·공연·회차 공지용으로 유지한다. 회원별 notification은 member_id, notification_type, title(200자), content(500자), created_at, read_at을 그대로 사용한다. 수신 주소는 member.email에서 조회하고 긴 메일 본문은 거래 정보로 별도 구성한다. QR 원문은 제외하고 로그인 후 확인할 링크만 제공한다.
- 일반 구매는 결제 승인과 티켓 발급 완료 시 구매자에게 예매당 한 번(TICKET), 양도는 COMPLETED 최초 전환 시 판매자와 구매자에게 각각 한 번(TRANSFER) 알린다. 알림은 거래 트랜잭션에서 저장하고 커밋 성공 후 메일을 발송한다. 롤백·완료 결과 재조회 시 발송하지 않는다. 메일 실패가 거래 결과를 바꾸지 않도록 한다.
- payment_history는 결제 이벤트, transfer_status_history는 매물·주문 상태 변경, ticket_transfer_history는 소유자·입장 코드 이전을 기록한다. 이력과 알림의 read_at을 메일 발송 증빙으로 사용하지 않는다.
- notification의 email_status, email_sent_at, email_retry_count, email_next_retry_at으로 최종 상태 및 재시도를 관리한다. 구매·양도·취소·환불 알림 저장과 실제 SMTP 발송 성공을 구분한다.
- 양도 동의 증빙은 transfer_listing의 seller_agreed_at, seller_terms_version과 transfer_order의 buyer_agreed_at, buyer_terms_version에 기록한다.

**거래 전 필수 동의 (약관 문구와 거부 동작 검증 필요)**

- 판매자는 등록 전 정산액·지급 시점·예외 보류 조건, 완료 후 사용 및 환불 권리 이전, 공연 취소 시 차액 미보전을 확인한다.
- 구매자는 공개 구매 신청 또는 지정 양도 수락 전 양도액·수수료·총액, 소유권 이전 시점, 완료 후 단순 변심 취소 제한과 재양도 금지, 공식 취소·일정 변경 시 환불 기준을 확인한다. 무료 거래도 동의를 받는다.
- 양도 약관 버전은 현재 1.2다. 지정 주문 생성 시 구매자 동의 시각과 버전은 NULL이며 수락 시 기록한다. 일반 예매 및 양도 결제에서 주최 측 사정으로 공연 취소·일정 변경 시 안내 후 수수료 포함 전액 자동 환불됨을 별도 필수 체크로 고지한다. 무료 건은 취소 후 환불액이 0원임을 안내한다.

양도 완료 시 다음 업무를 하나의 트랜잭션으로 처리한다.

1. 기존 입장 코드 폐기
2. 티켓 소유자 변경
3. 신규 입장 코드 발급
4. 티켓 이전 이력 생성
5. 양도 상태 이력 생성
6. 양도 매물 및 주문 완료 처리
7. 정책에 따른 정산 대상 생성

양도 이후에도 다음 정보를 유지한다.

- 최초 예매자
- 기존 예매 정보
- VALID 상태의 예매 상세
- SOLD 상태의 회차 좌석
- 양도 대상이 아닌 다른 티켓의 소유자 및 입장 코드

양도받은 티켓을 새로운 공연 예매로 생성하지 않는다.

### 17.7 예매 취소 및 모의 환불

- 일반 취소는 원예매자 본인이 현재 소유한 유효 티켓만 전체 또는 일부 선택한다. 양수인은 일반 취소할 수 없다.
- 주최 측 공연 취소·일정 변경은 해당 회차를 종료하고 안내 후 자동 전액 모의 환불한다. 선점·결제 대기 등 충돌 건은 해소 후 재시도한다.
- 최초 예매자의 권리와 현재 티켓 소유권을 확인한다.
- 취소 마감 시각과 취소 정책을 검증한다.
- 사용 완료된 티켓 및 양도 진행 중이거나 양도 완료된 티켓을 확인한다.
- 양도된 티켓을 원예매자가 임의로 회수할 수 없도록 한다.
- 예매 당시 적용된 정책 정보를 보존한다.
- 원결제 잠금을 통해 진행 및 완료 환불 합계가 승인 금액을 초과하지 않도록 한다.
- 환불액이 0원이면 별도의 실제 환불 처리를 생성하지 않는다.
- FAILED 환불은 기존 설계에 따라 동일 환불 행의 재사용을 검토한다.
- 완료된 취소 및 환불의 중복 처리를 방지한다.

취소 완료 시 관련 상태를 일관되게 변경한다.

- 티켓 VOID
- 입장 코드 REVOKED
- 예매 상세 CANCELLED
- 일반 취소 좌석 AVAILABLE, 회차 취소·일정 변경 좌석 BLOCKED
- 유효 예매 상세가 남으면 PARTIALLY_CANCELLED, 모두 취소되면 CANCELLED

### 17.8 거래 기록 보존

- 예매, 결제, 티켓, 입장, 양도, 취소 및 환불 거래는 상태 변경과 이력을 중심으로 관리한다.
- 거래 기록을 일반적인 CRUD 물리 삭제 방식으로 제거하지 않는다.
- 회원, 공연, 회차 삭제는 기존 거래 및 FK 관계를 확인한다.
- 정책 개정은 기존 거래에 적용된 정책 및 금액을 훼손하지 않도록 관리한다.
- 새로운 정책으로 과거 거래 금액을 재계산하지 않는다.

## 18. React 및 Thymeleaf 연동

### 18.1 프런트엔드 소스

프런트엔드 원본은 프로젝트 루트의 front/에서 관리한다.

```text
front/src/
├── admin/
├── ai/
├── api/
├── cancellation/
├── common/
├── entry/
├── main/
├── member/
├── performance/
├── reservation/
├── ticket/
├── transfer/
├── utils/
├── App.jsx
├── App.css
├── main.jsx
└── index.css
```

- JSX는 화면 및 컴포넌트를 담당한다.
- api는 Spring Boot REST API 통신을 담당한다.
- utils는 입력 검증 및 표시 형식 관련 기능을 담당한다.
- common은 여러 화면에서 사용하는 공통 UI를 담당한다.
- 기존 프런트엔드 디자인과 스타일을 가능한 유지한다.
- React에서 DB 및 Python AI 서버에 직접 접근하지 않는다.

### 18.2 화면 파일 네이밍

| 기능 | 접미사 |
|---|---|
| 전체 조회 | List |
| 개별 조회 | Detail |
| 등록 | Insert |
| 수정 | Update |
| 삭제 | Delete |
| 결제 | Payment |
| 이력 | History |

예시

```text
MemberInsert.jsx
MemberDetail.jsx
MemberUpdate.jsx
MemberDelete.jsx

ReservationList.jsx
ReservationDetail.jsx
ReservationInsert.jsx
ReservationSeat.jsx
ReservationPayment.jsx

TransferList.jsx
TransferDetail.jsx
TransferInsert.jsx
TransferPayment.jsx
TransferHistory.jsx
TransferOrderDetail.jsx

CancellationList.jsx
CancellationDetail.jsx
CancellationInsert.jsx

EntryList.jsx
EntryDetail.jsx
EntryInsert.jsx
```

- 실제 업무에서 필요한 화면을 생성한다.
- 거래 기록 삭제가 허용되지 않는 업무에는 Delete 화면을 강제하지 않는다.
- 회원 전체 조회 등 관리 기능은 관리자 화면에서 처리한다.
- 예매 결제는 reservation/ReservationPayment.jsx에서 처리한다.
- 양도 결제는 transfer/TransferPayment.jsx에서 처리한다.
- 공통 결제 수단 UI는 common/PaymentMethod.jsx를 사용한다.

### 18.3 Vite 빌드 설정

현재 Vite 설정은 다음과 같다.

```javascript
base: '/react/',

build: {
    outDir: '../src/main/resources/static/react',
    emptyOutDir: true
}
```

- React 빌드 결과물은 static/react/에 생성한다.
- static/react/는 빌드 결과물 전용 디렉터리다.
- emptyOutDir 설정에 의해 기존 내용이 삭제될 수 있으므로 수동 관리 파일을 두지 않는다.
- 정적 리소스 URL은 /react/ 경로와 실제 생성된 파일 경로를 일치시킨다.
- 해시가 포함된 JavaScript 및 CSS 파일명을 직접 고정하지 않는다.
- React 원본 수정은 front/에서 진행한다.
- 생성된 번들을 직접 수정하지 않는다.

### 18.4 업무별 Thymeleaf 진입 HTML과 자동 갱신

- templates/{domain}/{domain}_axiosreact.html은 동일한 React 앱의 진입점이다. JSX 화면별로 HTML을 만들지 않는다.
- front/에서 npm run build 성공 후 package.json의 postbuild가 static/react/index.html을 읽고 titles 객체의 main, member, performance 항목을 순회한다. mkdirSync로 대상 폴더를 생성하고 업무별 title을 반영해 writeFileSync로 다음 파일을 갱신한다.

```text
src/main/resources/templates/
├── main/main_axiosreact.html
├── member/member_axiosreact.html
└── performance/performance_axiosreact.html
```

- 빌드 시 세 HTML이 덮어써진다. 해시 파일명이나 화면 본문은 템플릿에서 수동 관리하지 않는다. 원본 HTML은 front/index.html, React 진입점은 front/src/main.jsx, 화면 경로는 front/src/App.jsx에서 관리한다.
- 새 업무를 실제 구현할 때만 titles에 도메인명과 화면 제목을 등록한다. 경로 매핑은 13.1절을 따른다.
- 업무별 제목이 다르므로 전체 HTML 해시 일치를 요구하지 않는다. 세 템플릿의 참조 JS·CSS가 현재 빌드 결과와 일치하는지 확인한다.

### 18.5 Axios 및 API 통신

- 회원 기능은 front/src/api/memberApi.js와 axiosInstance.js를 사용한다. baseURL은 /api이며 세션 쿠키를 사용한다.
- 요청 인터셉터는 POST·PUT·PATCH·DELETE 전 CSRF 토큰을 조회해 응답의 headerName과 token을 사용한다. 응답 인터셉터는 로그인 실패를 제외한 401에서 사용자 상태를 초기화한다.
- App.jsx는 최초 진입 및 새로고침 시 GET /api/members/me로 회원 상태를 복구한다. 회원 화면은 해당 상태를 재사용하고 수정 성공 시 갱신한다.
- 입력 화면은 항목별 실시간 검증과 제출 전 최종 검증을 함께 수행한다. 오류는 해당 입력란 아래에 표시한다. API의 유효성 검증과 DB 제약은 유지한다.
- 다른 업무의 메모리 기반 시연 데이터는 실제 API 연동 결과로 간주하지 않는다. 소유권·권한·금액·거래 상태는 서버에서 판단한다.

### 18.5.1 공연 화면과 포스터 관리

- App.jsx와 performanceApi.js는 기존 axiosInstance를 통해 목록과 카테고리를 요청한다. 상세 화면은 선택한 공연 ID로 개별 조회한다. API 오류를 시연용 목록으로 덮지 않는다.
- 홈·예매·양도·AI 추천 메뉴와 기존 배너, 장르 아이콘 8개(공연장 포함), 추천 공연, 전시·문화생활, 상세 화면 및 이동 경로를 유지한다. 배너 아래 오픈 안내는 회차 정보를 활용하며 공지 관리 API와 홈 화면 연결은 별도 확인한다.
- 예매 화면의 전체 공연·예매 가능·오픈 예정·랭킹 탭을 유지한다. 오픈 예정은 다음 예매 시작 시각순으로 표시한다. 랭킹은 안내만 제공한다. 실제 집계 전 순위나 예매율을 만들지 않는다.
- 예매 구현 후 reservation과 reservation_item으로 확정된 유효 예매 매수 집계를 검토한다. 취소분 및 양도에 따른 중복을 제외하고 집계 기간과 분모를 먼저 확정한다. 랭킹 테이블은 미리 추가하지 않는다.
- 좌석 조회·선점, 예매, 테스트 결제와 보유 티켓 조회는 서버에 연동했다. 미연동 할인·취소·양도 조건과 시연 화면을 구분한다. 시연 식별자와 가격을 실제 선점·결제에 보내지 않는다. 미연동을 이유로 화면을 일괄 차단하지 않는다.
- 포스터 원본 134개(공개 자료 114개, 자체 제작 20개)는 front/public/images/performance/poster/{genre}/에서 관리한다. Vite가 static/react/images/ 아래로 복사한다. performance.poster_url에는 /react/images/performance/poster/{genre}/{파일명}을 저장하고 posterUrl로 전달한다.
- 지역별 동일 작품은 이미지를 공유한다. 이미지 로딩 실패 시 기존 CSS 포스터를 표시한다. 외부 자료는 공개 배포 전 이용 조건을 확인한다. 복수 스틸컷 저장은 미구현이며 스키마 변경은 별도 협의한다.

### 18.6 후속 검토 사항

- 후속 업무별 React Router 경로와 직접 접근용 MVC 매핑, 관리자 중첩 경로, 미인증·권한 부족 시 동작을 검토한다.
- 브라우저 새로고침 시 사라지는 시연 데이터는 해당 기능 개발 시 실제 API 조회로 교체한다.

## 19. AI 에이전트 및 외부 연동

예정된 호출 구조는 다음과 같다.

```text
React
    ↓ Axios
Java Spring Boot
    ↓
Python FastAPI
    ├── Ollama
    │   └── Qwen 3.5 2B
    └── scikit-learn
```

- Java 백엔드가 인증, 권한 및 업무 데이터 접근을 담당한다.
- Python FastAPI는 AI 분석과 예측 및 자연어 응답을 담당한다.
- 브라우저에서 Python 서버를 직접 호출하지 않는다.
- AI가 티켓 소유권, 최종 가격, 승인 여부 및 입장 가능 여부를 결정하지 않는다.
- AI는 사용자 안내, 질문 분석 및 양도 가능성 예측 등을 보조한다.
- 실제 데이터와 정책에 근거하여 응답한다.
- AI 장애가 핵심 예매 및 결제 거래를 중단시키지 않도록 한다.
- AI 연동을 위한 타임아웃, 실패 대응 및 데이터 범위는 구현 단계에서 확정한다.
- 민감정보 및 불필요한 개인정보를 AI 서버로 전달하지 않는다.

## 20. 테스트 및 검증 기준

### 20.1 테스트 원칙

- JUnit 및 기존 Spring Boot 테스트 환경을 사용한다.
- ArchUnit은 추가하지 않는다.
- 테스트 패키지는 실제 업무 패키지와 대응시킨다.
- Given, When, Then 구조를 기본으로 검토한다.
- 무조건적인 TDD 및 특정 테스트 슬라이스 사용을 강제하지 않는다.
- 실제 업무 위험을 검증하는 테스트를 작성한다.
- 단순히 구현 내용을 복제한 테스트를 작성하지 않는다.
- 단위 테스트와 DB 및 컨텍스트 통합 테스트를 목적에 따라 구분한다.
- H2 성공으로 Oracle 전용 제약 및 잠금 검증을 대체하지 않는다.
- 현재 설계서의 테스트 항목과 구현 상태를 연결하여 관리한다.
- 구현 완료, 테스트 완료 및 미검증 상태를 구분한다.

### 20.2 주요 검증 항목

- 회원가입 정상 및 중복 처리
- 비밀번호 해시 저장 및 인증 실패
- 탈퇴 회원 및 제재 회원 제한
- 본인과 다른 사용자의 접근 권한
- 일반 회원 및 운영자 권한
- 공연 공개 여부와 판매 기간
- 동일 좌석 동시 선점
- 여러 좌석 중 일부 확보 실패 및 롤백
- 회원별 매수 제한 경합
- 선점 만료 및 결제 경합
- 결제 응답 유실 및 재시도
- 티켓 중복 발급 방지
- 양도 중복 등록 및 구매 방지
- 양도 중 예외 발생 시 전체 롤백
- 기존 입장 코드 재사용 방지
- 중복 입장 방지
- 양도와 입장 경합
- 전체·부분 취소 및 중복 환불 방지
- 승인 금액 초과 환불 방지
- AI 장애 및 외부 연동 실패 처리

### 20.3 실행 검증 명령

아래 명령은 사용자가 명시적으로 실행을 요청한 범위에서 사용한다.

```powershell
.\gradlew.bat --version
.\gradlew.bat help
.\gradlew.bat dependencies
.\gradlew.bat compileJava
.\gradlew.bat bootJar
.\gradlew.bat test
.\gradlew.bat build
.\gradlew.bat bootRun
```

프런트엔드 명령은 front 디렉터리에서 실행한다.

```powershell
npm ci
npm run dev
npm run build
npm run preview
```

- 명령어가 문서에 포함되어 있다는 사실을 실행 허가로 간주하지 않는다.
- 실행 후 결과, 실패 원인 및 남은 검증 항목을 명확히 보고한다.
- 기존 빌드 결과와 현재 실행 검증을 구분한다.

## 21. Git 형상관리

### 21.1 브랜치 관리 전략

현재 개인 프로젝트에서는 main + feature 전략을 사용한다.

GitHub 연동은 추후 진행한다.

```text
main
├── chore/environment
├── chore/database
├── feature/react-entry
├── feature/member
├── feature/auth
├── feature/performance
├── feature/reservation
├── feature/payment
├── feature/ticket
├── feature/entry
├── feature/transfer
└── feature/cancellation
```

- main은 검증된 개발 기준 상태로 유지한다.
- 작업 시작 시 현재 브랜치와 변경사항을 확인한다.
- 기능별 작업 브랜치를 생성한다.
- 모든 브랜치를 미리 생성하지 않는다.
- 의미 있는 작업 단위별로 커밋한다.
- 하나의 기능을 여러 커밋으로 나누어 관리할 수 있다.
- 코드 리뷰 및 검증 후 main에 병합한다.
- 정상적으로 병합된 작업 브랜치는 필요에 따라 삭제한다.
- develop 브랜치는 현재 도입하지 않는다.
- GitHub 원격 저장소 연동 및 Push는 사용자 요청 후 진행한다.

### 21.2 커밋 메시지 규칙

| 접두사 | 용도 |
|---|---|
| feat | 새로운 기능 구현 |
| fix | 오류 수정 |
| refactor | 코드 구조 개선 |
| chore | 환경설정 및 의존성 관리 |
| docs | 문서 작성 및 수정 |
| test | 테스트 작성 |
| style | 서식 및 코드 정렬 |

커밋 메시지는 접두사 이후 한글로 작성한다.

예시

```text
feat: 회원 Entity 및 Repository 구현
feat: 회원가입 기능 구현
fix: 중복 회원가입 검증 오류 수정
refactor: 회원정보 조회 로직 개선
test: 회원가입 중복 검증 테스트 작성
```

### 21.3 Git 작업 진행 방식

사용자가 Git 활용 방법을 직접 학습하는 것을 중요하게 생각한다.

- Git 명령어의 의미와 작업 순서를 설명한다.
- 사용자가 직접 Git 명령어를 실행하는 것을 기본으로 한다.
- 브랜치 생성, 스테이징, 커밋 및 병합 시점을 안내한다.
- 커밋할 변경 범위와 커밋 메시지를 제안한다.
- 사용자 요청 없이 git add, commit, switch, merge, push 등을 실행하지 않는다.
- git reset 및 기존 변경사항 삭제 작업을 임의로 수행하지 않는다.
- Git 상태, 로그, diff 등 읽기 전용 검토는 가능하다.
- 기존 사용자 변경사항을 다른 작업과 섞어 커밋하지 않는다.

### 21.4 Git 관리 대상

Git으로 관리한다.

- Java 소스 코드
- 테스트 코드
- Gradle 설정 및 Wrapper
- Spring Boot 공통 설정 파일
- H2 초기화 SQL
- front 소스 코드
- package.json 및 package-lock.json
- 현재 React 빌드 결과물
- 현재 생성된 Thymeleaf 템플릿
- .gitignore 및 .gitattributes
- AGENTS.md

Git에서 제외한다.

- .gradle
- build
- .idea
- IDE 개인 설정
- node_modules
- 로컬 환경설정
- .env 및 민감정보
- H2 실행 DB 파일
- 로그 파일
- 운영체제 생성 파일
- 현재 docs 디렉터리
- 개인 개발 과정 기록 및 설계 이미지

문서 및 빌드 결과물 관리 정책은 추후 사용자 결정에 따라 변경한다.

## 22. 개발 진행 현황

2026-12-17 기준 개발 진행 기록이다.

| 회차 | 진행 내용 | 상태 |
|---|---|---|
| 0회차 | Git 형상관리 환경 구축 | 완료 |
| 1회차 | 프로젝트 개요 및 개발환경 소개 | 완료 |
| 2회차 | build.gradle 및 사용 기술 분석 | 완료 |
| 3회차 | 시스템 아키텍처 및 프로젝트 구조 | 완료 |
| 4회차 | 백엔드 개발 규칙 확립 | 완료 |
| 5회차 | application 환경설정 분석 | 완료 |
| 6회차 | Gradle 최초 빌드 및 검증 | 완료 |
| 7회차 | H2 데이터베이스 설계 및 초기화 검토 | 완료 |
| 8회차 | Spring Boot 최초 기동 및 DB 연동 | 완료 |
| 9회차 | Thymeleaf와 React 진입 구조 구현 | 완료 |
| 10회차 | 회원 모델 및 회원가입 API | 커밋 35a1028 |
| 11회차 | 본인 조회·수정·탈퇴 기본 로직과 화면 매핑 | 커밋 9601e26 |
| 12회차 | DB 회원 인증, 로그인·로그아웃 및 세션 관리 | 커밋 7ab5c9f |
| 13회차 | React Router, Axios 회원 연동, 항목별 검증, 중복확인과 마이페이지 | 누락 보완 후 main 병합 완료 |
| 14회차 | 공연·공연장·회차 공개 조회, React 연동 및 H2 시연 데이터 확충 | f9a1d7d, main 병합 완료 |
| 15회차 | 좌석·등급·가격 및 회차별 좌석 상태 조회 | 완료 |
| 16회차 | 보안문자 인증, 좌석 선점 및 만료 | 완료 |
| 17회차 | 회원별 예매 내역·상세 및 결제 준비 | 완료 |
| 18회차 | 토스페이먼츠 테스트 결제·승인 이력·멱등성 및 복구 | 완료 |
| 19회차 | 모바일 티켓 자동 발급·조회 및 React 연동 | d7114b7, main 병합 완료 |
| 20회차 | 입장 코드 발급 및 모바일 QR 표시 | 구현 완료 |

위 완료 상태는 사용자 실행 보고 및 기존 결과물 확인을 포함한 회차별 진행 기록이다.

모든 업무 기능과 테스트가 완료되었다는 의미는 아니다.

### 22.1 기존 Git 커밋 이력

```text
91cc927 chore: StageLink 백엔드 프로젝트 초기 구성
00a6adf chore: StageLink 환경설정 정비
9ea8b7a chore: H2 Console 접근 설정 및 DB 초기화 검증
04f30d7 feat: React 프론트엔드 통합 및 Thymeleaf 화면 진입 구현
b0c2a9e docs: 1~9회차 개발 결과 및 백엔드 개발 지침 최신화
35a1028 feat: 회원 데이터 모델 및 회원가입 API 구현
9601e26 feat: 회원정보 조회 수정 및 탈퇴 기본 기능 구현
7ab5c9f feat: Spring Security 기반 회원 인증 및 세션 로그인 구현
479bf28 feat: React 및 Axios 회원 기능 연동과 실시간 유효성 검사 및 중복확인 구현
13d61a2 fix: 마이페이지 준비 화면 및 React 빌드 산출물 누락 보완
e4c75a7 docs: 13회차 개발 결과 및 React 화면 처리 기준 확정
f9a1d7d feat: 공연·공연장·회차 조회 API 구현 및 React 화면 연동 (제목 요약)
```

13회차의 ComingSoon.jsx 및 빌드 파일 누락은 13d61a2에서 보완했다. 14회차 종료 시 main과 feature/performance가 f9a1d7d를 가리키는 것을 확인했다. 새 작업 전 실제 브랜치와 변경사항을 다시 확인한다.

### 22.2 현재 확인된 구현 사항

- Gradle 프로젝트 및 기본 의존성 구성
- H2 및 Oracle 환경설정 분리
- H2 DDL 및 초기 데이터 작성
- H2 초기화 및 한글 데이터 조회 테스트
- SecurityConfig H2 개발용 설정
- StageLinkApplication의 SecurityConfig 명시 등록
- front 디렉터리 편입
- Vite 빌드 결과물 자동 배치
- MainReactController, MemberReactController, PerformanceReactController의 진입 HTML 반환과 React Router 내부 이동
- 공연 조회 GET 5종과 React 목록·검색·필터·오픈 일정·상세 연동, H2 시연 데이터 및 로컬 포스터 구성
- DB 회원 인증, Axios 및 CSRF 연동, 가입·조회·수정, 탈퇴 기본 로직과 접근 차단
- 로그인·가입·정보 수정 화면의 항목별 검증, 비밀번호 표시 전환, 중복확인 API와 버튼, 모바일 헤더와 마이페이지 메뉴
- Spring Boot 메인 화면 진입과 실행형 JAR 결과물은 초기 개발 단계 확인 기록이다.

### 22.3 검증 결과와 남은 범위

- 사용자 실행 보고: 기존 회원 기능 통합 테스트, 프런트 입력 검증과 H2 테스트를 통과했다. 가입·수정에서 DB UNIQUE 제약에 따른 중복 저장 방지와 트랜잭션 롤백을 확인했다.
- 14회차 초기 데이터 기준 사용자 검증은 GET 5종에 대한 요청 8건이다. 카테고리·목록, 공연 1·2번 상세, 1번 공연장, 1·2번 회차 조회는 200, 99999번 상세는 404였다. 초기 H2 데이터와 FK 관계도 확인했다.
- 데이터 확충 후 사용자가 npm run build와 Spring Boot 재실행을 완료하고 공연 336건과 포스터 정상 출력을 확인했다. 초기 API 검증을 확충 후 전수 테스트로 간주하지 않는다.
- 정적 대조에서 SQL의 포스터 경로 134개와 원본·빌드 파일, 세 업무 템플릿의 JS·CSS 참조를 확인했다.
- 정적 확인: 5개 회원 URL을 하나의 memberView()에 매핑했고 React Router에도 같은 경로가 있다. 위 결과는 최종 변경 후 서버 실행 검증과 구분한다.
- 회원 회귀 검증 항목: 다시 빌드한 Spring Boot에서 회원 URL 직접 접근·새로고침, 세션 복구, 신규 중복확인 API 및 입력 변경 후 재확인, 본인 이메일 유지, 마이페이지와 준비 중 메뉴의 내부 이동을 확인한다.
- 탈퇴 거래 제한과 DELETE API 개방은 예매·티켓·양도 연동 후 별도로 검증한다.

### 22.4 19회차 완료 및 잔여 검증

- 10c62c3 — Ticket, TicketDTO, TicketRepository, TicketService, TicketRestController, TicketReactController 구현 및 PaymentService 연계. 정상 승인과 복구 모두 applyApprovedPayment에서 issueTickets를 호출한다. 기존 승인 반영 트랜잭션에 참여해 유효 예매 상세별로 티켓을 1매씩 발급한다. 예매 잠금, 기존 발급 확인, reservation_item_id 유일성 제약을 유지한다.
- 1879213 — H2 2.4.240에서 상태 CHECK 평가 중 발생한 23514·90098 오류 대응으로 2.5.252 적용. 장시간 기동 후 재발 여부는 29회차 통합 검증에 포함한다.
- 84584e4 — 공연·회차 수를 늘리지 않고 초기 일정과 예매 기간 조정. 16.3절 참조.
- d7114b7 — GET /api/tickets 및 GET /api/tickets/{ticketId}로 현재 소유자의 목록·상세 조회. 비인증·타인 접근 차단. 내 예매와 결제 완료에서 /tickets 및 /tickets/{ticketId}로 연결한다. 주문별 목록은 reservationId로 필터링하고 상세에는 실제 ticketId를 사용한다.
- 사용자 검증 기록상 혼합 등급 2매 결제 후 각각 발급됐고 동일 승인 순차 재요청 후에도 승인 이력 1건과 티켓 2매가 유지됐다. 동시 요청이나 TEST 12 복구 시 발급의 실행 결과는 별도 기록으로 확인한다.
- IntelliJ 정적 분석 오류 8건·경고 30건은 당시 보고 수치다. 최종 코드 정리 단계에서 재확인한다. 입장 코드·QR, 현장 입장, 양도, 취소·환불은 19회차 완료 범위에 포함하지 않는다.

## 23. 회원 개발 순서 및 설계 기준

10회차부터 진행한 회원 개발의 기준이다. 기존 브랜치와 작성한 클래스는 재사용한다.

### 23.1 회원 기능 착수 당시 절차

1. Git 상태 및 현재 브랜치 확인
2. feature/member 브랜치에서 작업 시작
3. member 테이블 DDL 및 설계 명세 검토
4. 회원 기능 범위와 데이터 흐름 설명
5. 패키지 및 클래스 작성 준비

### 23.2 클래스 작성 순서

```text
1. Member.java
2. MemberDTO.java
3. MemberRepository.java
4. MemberService.java
5. MemberRestController.java
6. MemberReactController.java
```

실제 입력 및 응답 데이터 계약에 따라 필요한 DTO를 추가한다.

MemberRestriction 및 Organizer 관련 클래스는 기능 범위와 구현 시점을 확인한 후 추가한다.

### 23.3 회원 테이블 기준

| DB 컬럼 | Java 필드 | DB 타입 |
|---|---|---|
| member_id | memberId | NUMBER(18,0) |
| login_id | loginId | VARCHAR2(50) |
| password_hash | passwordHash | VARCHAR2(255) |
| member_name | memberName | VARCHAR2(50) |
| email | email | VARCHAR2(254) |
| phone | phone | VARCHAR2(20) |
| role | role | VARCHAR2(30) |
| status | status | VARCHAR2(30) |
| withdrawn_at | withdrawnAt | TIMESTAMP(6) |
| created_at | createdAt | TIMESTAMP(6) |
| updated_at | updatedAt | TIMESTAMP(6) |

실제 schema-h2.sql과 대조하여 구현한다.

### 23.4 13회차 기준 회원 구현 범위

- 회원 PK는 IDENTITY, 역할·상태는 문자열로 매핑한다. 생성·수정·탈퇴 시각은 Service에서 UTC 기준으로 관리한다.
- 회원가입은 POST /api/members, 본인 조회·수정은 GET·PUT /api/members/me를 사용한다. 회원가입 역할과 상태는 서버가 USER와 ACTIVE로 지정한다.
- MemberDTO의 비밀번호는 WRITE_ONLY다. 가입은 @Validated(MemberDTO.Signup.class), 수정은 @Valid로 검증한다. 비밀번호를 변경하지 않으면 기존 해시를 유지한다. 상세 기준은 12.3절에 따른다.
- 인증과 세션 처리는 14절, 중복확인과 저장 무결성은 16.4절, 업무별 HTML과 Axios 연동은 18절을 따른다.
- 회원탈퇴 API에 거래 제한 검사와 세션 종료를 연결했다. WITHDRAWN 상태와 탈퇴 시각 기록, 탈퇴 차단 조건 및 화면 연결은 26회차에 검증한다.

### 23.5 남은 회원 정책

- 아이디·이메일의 대소문자 정규화와 탈퇴 후 재가입 정책은 별도 확정한다.
- 제재 및 주최자 관련 처리는 실제 업무 구현 시 범위를 정한다.

## 24. 이후 개발 순서

### 24.1 20회차 입장 코드 발급 및 모바일 QR 표시 구현 완료

- 백엔드 커밋 5e18237. 정상 승인과 복구의 공통 트랜잭션에서 신규 티켓별로 최초 인증정보를 발급한다. 기존 시드 티켓에는 인증정보가 없을 수 있다.
- GET /api/tickets/{ticketId}/access-code는 현재 소유자와 활성 상태를 확인하고 서버 UTC 기준 60초 고정 구간의 HMAC 기반 토큰을 반환한다. 응답은 no-store다. QR을 열 때마다 60초가 새로 시작되지는 않는다.
- React는 qrcode.react로 티켓 상세와 헤더 티켓 팝업에 QR을 표시한다. 만료 시 자동 갱신하며 토큰 원문을 저장하거나 기록하지 않는다. 회차별 목록, QR 확대, 구역별 좌석 번호와 내 자리 표시를 지원한다.
- 결제창은 너비 768px 이하에서 self로 이동하고 그 외에는 SDK 기본값을 따른다. 프론트엔드 빌드 성공. 사용자가 QR 자동 갱신을 확인하고 모바일 결제 및 팝업 테스트 완료를 보고했다. 실제 기기별 검증 범위는 미확인이다.
- 20회차 백엔드 TEST01~12 통과(인수인계 및 사용자 실행 결과 기준). TEST07에서 QR 반복 조회 전후 인증정보 ID·버전·발급 시각과 건수가 유지됐다.
- TEST08에서 동일 결제 승인 재요청은 HTTP 200과 기존 APPROVED 결과를 반환했다. 최초 승인 시각, 승인 결제 1건, 승인 이력 1건, 티켓 2건 및 입장 인증정보 2건이 유지됐다. 순차 재요청을 검증했으며 동시 요청은 검증 범위에 포함하지 않았다.
- TEST09 타인 소유 티켓은 404, TEST10 비로그인 요청은 401, TEST11 본인 소유 USED·LOCKED 티켓은 각각 409로 QR 조회가 차단됐다. VOID는 별도로 실행하지 않았다.
- 소유권 이전 시 기존 코드 폐기와 신규 발급은 23회차, 현장 스캔과 USED 처리는 25회차다.

### 24.1.1 21~23회차 구현 및 검증 현황 (2026-12-19)

- feature/transfer-listing에서 DB·데이터 접근(0a21c68), 서비스·API(2f5abd7), 예매·티켓 화면(9f18b98), 양도 화면(7dff9f9), 운영 화면(9c00292), React 빌드 결과(a5394b3)를 커밋했다. 커밋과 main 병합은 사용자가 직접 한다.
- 양도 등록·조회, 공개 구매 주문 생성, 지정 주문 수락·거절, 철회·만료, 결제 복구를 작성했다. 잠금 후 상태 재검증과 H2 지정 수락 대기 조합(티켓 LOCKED, 매물 OPEN, 주문 PENDING_ACCEPTANCE)을 반영했다.
- 유료 주문은 PAID 이후 기존 티켓 ID를 유지해 소유자를 변경하고 이전 입장 코드를 폐기한 뒤 새 버전을 발급한다. 양도 이력·정산 저장과 주문 COMPLETED, 매물 CLOSED, 티켓 ACTIVE 전환을 처리한다. 무료 거래는 결제·정산 행을 만들지 않는다.
- React에 양도 티켓 찾기, 양도 등록, 지정 양도, 거래 내역, 계좌 관리, 정산 내역을 연결했다. 공연 상세에서 양도 조회, 예매 선점 취소, 0원 예매, 필수 동의 및 결제 기한 안내도 작성했다.
- 별도 임시 복사본에서 Java 컴파일과 기존 H2 기동 테스트 및 프론트 빌드가 성공했다. 사용자가 원본에서 React를 재빌드했다. 신규 업무 전체의 JUnit·브라우저·동시성 검증은 완료하지 않았다. 이전 임시 복사본 실행 승인을 후속 실행 승인으로 간주하지 않는다.

**다음 작업 — 21~23회차 통합 테스트**

1. H2 초기 데이터와 실제 ID를 먼저 확인한다. alice·carol의 인증 계좌와 bob의 미등록 상태, 미등록 판매 차단·모의 인증 실패와 성공·보유 티켓 선택을 검증한다.
2. 일반·지정, 유료·무료 거래에서 본인 매물 구매, 타인 접근, 실구매가 위반, 재양도, 필수 동의 누락을 차단하는지 확인한다. 지정 주문 생성과 수락 시 동의 값을 구분한다.
3. 동시 구매·수락·거절·철회, 기한 만료와 결제 충돌, 오래된 화면 재요청, 승인 결과 불명 및 복구를 점검한다. 미확정 결제를 임의 실패로 바꾸지 않는다.
4. 완료 및 재처리 전후 소유자, 활성 입장 코드 1건과 이전 코드 폐기, 이력·정산·알림 중복 여부를 대조한다. 모의 지급과 실제 입금을 구분한다. 오류 수정은 별도 커밋하고 검증 결과를 확인한 뒤 병합 여부를 결정한다.

### 24.2 전체 잔여 개발 순서

운영 화면 검증용 H2 데이터는 다음 초기화 시 반영된다. 현재 실행 중인 데이터에는 적용하지 않는다.

| 대상 | 확인할 결과 |
|---|---|
| 일반 회원 / 관리자 / 주최자 | 일반 회원에게는 상단 운영 버튼이 없다. 운영자는 본인 대시보드와 일반 화면을 오갈 수 있고 다른 역할의 URL·API는 차단된다. |
| 공연 9101 / 9102 | 관리자 검토 대기 → 승인 → 회차 및 가격 등록, 반려 사유 확인 → 기존 포스터 유지 후 재의뢰 |
| 회차 9103 · 슛 더 크로우 인천 특별공연 | 초기화 직후부터 150분 미만, 판매 2매·입장 1명. alice의 티켓 9103을 주최자가 처리하면 입장 2명, 재사용 거절. bob의 티켓 9104는 이미 사용한 상태다. |
| 회차 9104 · 포쉬 광주 특별공연 | 회차 전환, 입장 시간 외 차단, 좌석 선택·예매·취소 확인. 회차 번호와 티켓 번호는 별개다. |

- 운영 전제는 사전 계약·승인된 주최자다. 주최자가 공연 등록을 의뢰하면 관리자가 검토해 승인 또는 반려한다. 승인 후 관리자가 합의한 회차·가격·판매 일정을 등록한다. 계약·대행 수수료 정산은 별도 범위다.
- 신규 의뢰는 공식 좌석도가 연결된 13개 공연장 중 활성 좌석이 있는 곳만 받는다. 운영 전환 시 공연사·공연장·좌석 정보를 사전 등록하고 검증된 공연장을 DB에서 관리하는 것이 목표다. 현재 허용 목록은 OperationsService에 있다.
- 기존 주최자 계정으로 여러 공연을 관리한다. 현장 모드는 회차를 선택하고 QR을 확인한다. 별도 직원 계정 및 회차 배정은 후속 과제다. QR 원문은 기록하지 않는다.
- 실행 승인 후 검증 순서: 주최자 의뢰 → 관리자 반려·재의뢰·승인 → 회차 중복 및 등급별 가격 불일치 거절 → 판매 시작 전후 예매 → 부분·전체 취소와 환불 내역 → 입장·중복 차단 → 탈퇴 제한과 세션 종료. 다른 주최자·관리자의 입장 거부와 복수 브라우저 현황 갱신도 확인한다.

| 회차 | 작성한 범위 | 남은 작업 |
|---|---|---|
| 21~23 | 공식 양도·계좌·정산·알림 및 화면 | 24.1.1절 통합 검증, 메일 발송·재시도 검증 |
| 24 | 예매 상세에서 티켓 선택·예상액·취소 확정·모의 환불 이력 연결, 양수인 환불 조회 | 수수료 경계·중복·양수인 환불 검증 |
| 25 | 담당 주최자의 회차별 입장 API와 입력 화면 | 시작 1시간 전부터 종료 전까지 권한·시간 경계, 폐기 코드·동시 중복 입장 차단, 티켓·코드 USED 검증. 관리자는 조회만 가능 |
| 26 | 회원 탈퇴 사전 안내·제한 재검사 및 탈퇴 화면 연결 | 진행 중 거래·보유 티켓·정산·분쟁 차단 및 세션 종료 검증 |
| 27 | 관리자·주최자 의뢰·승인·판매 설정, 현황 갱신, 찜·후기·문의·알림·공지·FAQ 연결 | 권한 및 판매 일정 검증, 포스터·본문 이미지 처리, 계정별 화면 검증 |
| 28 | 기존 AI 추천 화면 및 Java 패키지 기반 | Python·FastAPI·모델 연동. 추천 메뉴를 유지하고 이상거래 분석은 관리자 판단 보조로만 사용한다. 자동 제재 금지 |
| 29 | 기존 H2 초기화 확인 | 전체 업무 통합·동시성·롤백·장시간 기동 검증과 정적 분석 |
| 30 | Oracle 대상 설계 | Oracle Database 26ai DDL·데이터 전환, 실제 DB에서 제약·무결성·잠금 재검증 및 최종 인수 |

- 공연 승인에는 PENDING·PUBLISHED·REJECTED와 rejection_reason을 사용한다. 일정 변경 취소 사유는 SCHEDULE_CHANGE다. Oracle 전환 시 계좌·동의·지급·메일 관련 컬럼과 제약까지 대조한다.
- community에 찜·후기·공지·FAQ·문의·답변·배너·프로모션 API를, notification에 회원 알림 처리를 작성했다. 회원 메뉴의 준비 중 화면과 실제 API 연결을 구분한다. 복잡한 CS·분쟁 처리와 감사 로그는 후순위다.
- H2 통합 검증, AI 연동, Oracle 전환 및 실제 Oracle 검증은 필수다. DB 변경이나 새 정책은 사용자와 먼저 협의한다.

## 25. 통합 검증 및 인수 기준

다음 주요 거래 흐름을 검증한다.

```text
회원가입
    ↓
로그인
    ↓
공연 및 회차 조회
    ↓
좌석 선택 및 선점
    ↓
모의 결제
    ↓
티켓 발급
    ↓
개별 티켓 양도
    ↓
신규 소유자 입장
```

별도의 취소 및 환불 흐름도 검증한다.

- 정상적인 업무 처리
- 인증 만료 및 권한 오류
- 네트워크 단절 및 동일 요청 재시도
- 서버 재시작
- 데이터베이스 동시 요청
- 예외 발생 시 전체 롤백
- Oracle 전용 제약 및 잠금 동작
- 외부 AI 장애 발생 시 핵심 업무 유지

README에는 실제 실행 명령, 환경변수 이름, 데이터베이스 준비 절차, DDL 및 시드 적용 순서를 관리한다.

실제 비밀번호 및 인증 토큰은 README에 작성하지 않는다.

## 26. 설계 근거 및 문서 관리

기존 설계 근거는 다음과 같다.

- docs/deliverables/StageLink_통합개발계획서.docx
- docs/deliverables/StageLink_데이터베이스설계서.docx
- docs/img/*.svg
- docs/reference/schema.json

2026-12-15 추가 인계 자료는 다음과 같다.

- StageLink 통합 개발 계획서 (최종).pdf
- StageLink_백엔드개발_1~9회차_인계서.md
- StageLink_AGENTS_업데이트안.md

최종 PDF와 인계서는 사용자 제공 자료다.

프로젝트 내부에 실제로 존재하는지 확인하지 않고 특정 경로를 가정하지 않는다.

설계 자료는 다음 원칙으로 활용한다.

1. 가장 최근에 사용자가 명시적으로 결정한 사항을 우선한다.
2. 최신 개발 인계사항과 현재 AGENTS.md를 개발 기준으로 사용한다.
3. 최종 통합 개발 계획서를 업무 설계 근거로 활용한다.
4. 실제 프로젝트 코드와 SQL을 현재 구현 상태의 근거로 활용한다.
5. 과거 설계서와 클래스 구조는 변경 이력을 확인하는 참고 자료로 활용한다.

docs/reference/schema.json은 문서 생성용 보조 자료이며 실행 DDL 및 실제 DB 검증 결과가 아니다.

설계 문서의 과거 일정과 완료 목표를 실제 구현 완료 사실로 간주하지 않는다.

설계와 코드가 충돌하면 차이, 영향 및 변경 필요성을 설명한다.

## 27. 미확정 사항 관리

다음 항목은 실제 기능 구현 및 사용자 논의를 통해 확정한다.

### 회원 및 인증

- 탈퇴 후 재가입, 탈퇴 제한 및 제재 예외 기준
- 신규 업무의 공개·보호 URL 및 Oracle 환경 보안 정책
- 외부 출처가 필요한 경우 CORS 설정과 운영 환경의 중복확인 요청 제한

### Entity 및 Repository

- FK Long 필드 및 객체 연관관계 선택
- 단방향 및 양방향 연관관계
- fetch, cascade 및 편의 메서드
- Enum 관리 위치
- 시간 및 금액 Java 타입
- 생성일 및 수정일 관리
- PK 생성 어노테이션
- JpaRepository 기본 메서드와 파생 쿼리 범위 내 페이징 적용

### API 및 Service

- 실제 CRUD 메서드명
- 업무별 URL 및 HTTP 상태 계약
- Optional 처리 방식
- 민감정보 분리 DTO 명칭
- 업무별 Service 의존 관계
- 교차 업무 잠금 순서
- 기존 선점·양도 만료 설정의 운영 환경 조정 여부
- 자동 실행 주기

### 환경 및 화면

- OSIV false 적용 및 검증
- JDBC UTC 시간대 설정
- 개발 및 운영 로그 분리
- Oracle DDL 및 실제 DB 연결
- 후속 업무별 Axios 오류 처리 및 재시도 정책
- Gradle과 npm 빌드 통합 여부

미확정 사항을 확정된 설계 규칙으로 임의 적용하지 않는다.

## 28. 개발 진행 및 결과 보고

모든 도메인에서 주요 구현 결정을 내리거나 변경할 때는 해당 회차·날짜와 함께 이 문서의 관련 절 또는 프로젝트에서 관리하는 개발 기록에 근거를 남긴다. 대화에서 설명한 내용도 문서에 반영한다. 12.3절을 예시로 사용한다.

- 어떤 요구사항과 위험을 고려했으며 어떤 대안 중 왜 이 방법을 선택했는지 기록한다.
- 실제 파일·메서드·API와 연결해 기술의 역할, 검증 책임, 조건·수치의 근거와 적용 예외를 설명한다.
- 정상·경계·실패 사례별 기대 결과와 실제 확인 결과를 구분한다. 정적 검토와 미실행 항목을 명시하고 후속 검증 시 결과를 갱신한다.
- 정책이 바뀌면 기존 결정의 변경 이유와 영향 범위를 남긴다. 비밀번호·토큰 등 실제 민감값은 기록하지 않는다.

각 기능 개발 및 검토는 다음 흐름을 기본으로 한다.

```text
요구사항 및 설계 검토
    ↓
Git 작업 브랜치 확인
    ↓
데이터베이스 및 업무 규칙 검토
    ↓
클래스 구조 및 데이터 흐름 설명
    ↓
사용자 코드 작성
    ↓
코드 리뷰
    ↓
문제점 수정
    ↓
사용자 요청 범위의 실행 검증
    ↓
커밋 범위 및 메시지 검토
    ↓
기능 완료 후 병합
```

코드 리뷰 결과는 다음 내용을 구분하여 보고한다.

- 정상적으로 적용된 부분
- 실제 오류 및 수정이 필요한 부분
- 설계와 코드의 불일치
- 보안 및 데이터 무결성 위험
- 단순 개선 권장사항
- 아직 결정되지 않은 사항
- 실행하여 확인한 항목
- 정적으로만 확인한 항목
- 미실행 검증 항목
- 다음 개발 단계

사용자가 질문한 내용을 우선 답변하고 불필요하게 전체 구조를 변경하지 않는다.

사용자가 직접 개발 과정을 이해하고 코드를 작성할 수 있도록 기술의 역할, 동작 원리 및 선정 이유를 설명한다.

개발 진행 중 새로운 기술적 결정이 확정되면 기존 지침의 상충 내용을 정리하고 AGENTS.md 업데이트 필요성을 안내한다.
