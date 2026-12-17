-- StageLink H2 development samples for all 41 tables.
-- Relative UTC timestamps keep future sessions bookable and past sessions completed.
-- Snapshot scenarios only: this script does not implement service transactions.
-- Fresh database only; constraints stay enabled. Explicit IDs are below 10000.
-- Identity sequences start at 10000 so new generated IDs do not collide with fixtures.
-- Development member password: password (raw BCrypt). No login endpoint is implemented.
-- BCrypt sample source: https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html
-- /dev-assets URLs are illustrative paths; no image files are supplied.
SET @seed_now = CAST(CURRENT_TIMESTAMP AT TIME ZONE 'UTC' AS TIMESTAMP);

-- member: 회원
INSERT INTO member (
    member_id, login_id, password_hash, member_name, email, phone, role, status, withdrawn_at, created_at, updated_at
) VALUES (
    1, 'admin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '운영자', 'admin@example.test', '01000000001', 'ADMIN', 'ACTIVE', NULL, DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO member (
    member_id, login_id, password_hash, member_name, email, phone, role, status, withdrawn_at, created_at, updated_at
) VALUES (
    2, 'organizer', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '주최자', 'organizer@example.test', '01000000002', 'ORGANIZER', 'ACTIVE', NULL, DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO member (
    member_id, login_id, password_hash, member_name, email, phone, role, status, withdrawn_at, created_at, updated_at
) VALUES (
    3, 'alice', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '김예매', 'alice@example.test', '01000000003', 'USER', 'ACTIVE', NULL, DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO member (
    member_id, login_id, password_hash, member_name, email, phone, role, status, withdrawn_at, created_at, updated_at
) VALUES (
    4, 'bob', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '이양수', 'bob@example.test', '01000000004', 'USER', 'ACTIVE', NULL, DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO member (
    member_id, login_id, password_hash, member_name, email, phone, role, status, withdrawn_at, created_at, updated_at
) VALUES (
    5, 'carol', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '박지정', 'carol@example.test', '01000000005', 'USER', 'ACTIVE', NULL, DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO member (
    member_id, login_id, password_hash, member_name, email, phone, role, status, withdrawn_at, created_at, updated_at
) VALUES (
    6, 'restricted', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '최제한', 'restricted@example.test', '01000000006', 'USER', 'ACTIVE', NULL, DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- category: 공연 카테고리
INSERT INTO category (
    category_id, category_code, category_name, sort_order, status, created_at, updated_at
) VALUES (
    1, 'MUSICAL', '뮤지컬', 1, 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO category (
    category_id, category_code, category_name, sort_order, status, created_at, updated_at
) VALUES (
    2, 'CONCERT', '콘서트', 2, 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO category (
    category_id, category_code, category_name, sort_order, status, created_at, updated_at
) VALUES (
    3, 'PLAY', '연극', 3, 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO category (
    category_id, category_code, category_name, sort_order, status, created_at, updated_at
) VALUES (
    4, 'CLASSIC', '클래식·무용', 4, 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO category (
    category_id, category_code, category_name, sort_order, status, created_at, updated_at
) VALUES (
    5, 'FAMILY', '아동·가족', 5, 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- venue: 공연장
INSERT INTO venue (
    venue_id, venue_name, region_code, address, contact_phone, description, status, created_at, updated_at
) VALUES (
    1, 'StageLink 테스트 공연장', 'SEOUL', '서울특별시 테스트로 1', '0200000001', '개발용 가상 지정석 공연장', 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- banner: 홍보 배너
INSERT INTO banner (
    banner_id, title, image_url, link_path, sort_order, starts_at, ends_at, status, created_at, updated_at
) VALUES (
    1, 'StageLink 샘플 공연 안내', '/dev-assets/banner.png', '/performance/1', 1, DATEADD('SECOND', -864000, @seed_now), DATEADD('SECOND', 1728000, @seed_now), 'PUBLISHED', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- promotion: 이벤트 및 프로모션
INSERT INTO promotion (
    promotion_id, promotion_type, title, content, image_url, starts_at, ends_at, status, created_at, updated_at
) VALUES (
    1, 'EVENT', '샘플 공연 기획전', '실제 혜택이 아닌 개발용 기획전입니다.', NULL, DATEADD('SECOND', -864000, @seed_now), DATEADD('SECOND', 1728000, @seed_now), 'PUBLISHED', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- faq: 자주 묻는 질문
INSERT INTO faq (
    faq_id, category_code, question, answer, sort_order, status, created_at, updated_at
) VALUES (
    1, 'BOOKING', '좌석 선점은 언제 만료되나요?', '서버가 반환하는 선점 만료 시각을 확인해 주세요.', 1, 'PUBLISHED', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO faq (
    faq_id, category_code, question, answer, sort_order, status, created_at, updated_at
) VALUES (
    2, 'TRANSFER', '양도 후 이전 코드를 사용할 수 있나요?', '이전 코드는 폐기되며 현재 소유자의 새 코드만 유효합니다.', 2, 'PUBLISHED', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- member_restriction: 회원 제재 이력
INSERT INTO member_restriction (
    restriction_id, member_id, restricted_by, restriction_type, reason, starts_at, ends_at, released_by, released_at, release_reason, created_at, updated_at
) VALUES (
    1, 6, 1, 'ALL', '개발용 이용 제한 사례', DATEADD('SECOND', -86400, @seed_now), DATEADD('SECOND', 604800, @seed_now), NULL, NULL, NULL, DATEADD('SECOND', -86400, @seed_now), DATEADD('SECOND', -86400, @seed_now)
);

-- organizer: 공연 주최자
INSERT INTO organizer (
    organizer_id, member_id, business_number, organizer_name, contact_phone, contact_email, status, created_at, updated_at
) VALUES (
    1, 2, '1234567890', '스테이지링크 테스트 주최사', '0200000000', 'organizer@example.test', 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- seat: 물리적 좌석
INSERT INTO seat (
    seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
) VALUES (
    1, 1, '1', 'A', 'A', '1', 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO seat (
    seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
) VALUES (
    2, 1, '1', 'A', 'A', '2', 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO seat (
    seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
) VALUES (
    3, 1, '1', 'A', 'A', '3', 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO seat (
    seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
) VALUES (
    4, 1, '1', 'A', 'A', '4', 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO seat (
    seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
) VALUES (
    5, 1, '1', 'A', 'A', '5', 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO seat (
    seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
) VALUES (
    6, 1, '1', 'A', 'A', '6', 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO seat (
    seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
) VALUES (
    7, 1, '1', 'A', 'A', '7', 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO seat (
    seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
) VALUES (
    8, 1, '1', 'A', 'A', '8', 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO seat (
    seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
) VALUES (
    9, 1, '1', 'A', 'A', '9', 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO seat (
    seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
) VALUES (
    10, 1, '1', 'A', 'A', '10', 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- notification: 회원 알림
INSERT INTO notification (
    notification_id, member_id, notification_type, title, content, read_at, created_at
) VALUES (
    1, 4, 'TRANSFER', '양도 완료', '새 소유자로 티켓이 이전되었습니다.', NULL, DATEADD('SECOND', -86400, @seed_now)
);
INSERT INTO notification (
    notification_id, member_id, notification_type, title, content, read_at, created_at
) VALUES (
    2, 6, 'REFUND', '모의 환불 완료', '개발용 모의 환불이 완료되었습니다.', NULL, DATEADD('SECOND', -863940, @seed_now)
);
INSERT INTO notification (
    notification_id, member_id, notification_type, title, content, read_at, created_at
) VALUES (
    3, 3, 'TRANSFER', '지정 양도 초대', '수락 대기 중인 지정 양도가 있습니다.', NULL, DATEADD('SECOND', -1200, @seed_now)
);
INSERT INTO notification (
    notification_id, member_id, notification_type, title, content, read_at, created_at
) VALUES (
    4, 3, 'SETTLEMENT', '정산 검토 안내', '개발용 분쟁 검토로 정산이 보류되었습니다.', NULL, DATEADD('SECOND', -600, @seed_now)
);

-- audit_log: 관리자 업무 기록
INSERT INTO audit_log (
    audit_log_id, actor_id, target_type, target_id, action_type, change_summary, occurred_at
) VALUES (
    1, 1, 'MEMBER_RESTRICTION', 1, 'RESTRICT', '개발용 제한 사례 등록', DATEADD('SECOND', -86400, @seed_now)
);
INSERT INTO audit_log (
    audit_log_id, actor_id, target_type, target_id, action_type, change_summary, occurred_at
) VALUES (
    2, 1, 'DISPUTE', 1, 'UPDATE', '분쟁 검토 시작 및 정산 보류', DATEADD('SECOND', -600, @seed_now)
);

-- performance: 공연 기준정보
INSERT INTO performance (
    performance_id, organizer_id, category_id, venue_id, slug, title, subtitle, running_minutes, intermission_minutes, min_age_months, cast_description, poster_url, description, status, created_at, updated_at
) VALUES (
    1, 1, 1, 1, 'sample-musical', 'StageLink 샘플 뮤지컬', NULL, 120, 15, 96, NULL, '/react/images/performance/poster/musical/sample-musical.svg', '실제 판매와 관계없는 개발용 공연', 'PUBLISHED', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO performance (
    performance_id, organizer_id, category_id, venue_id, slug, title, subtitle, running_minutes, intermission_minutes, min_age_months, cast_description, poster_url, description, status, created_at, updated_at
) VALUES (
    2, 1, 2, 1, 'sample-past-concert', '관람 완료 샘플 콘서트', NULL, 120, 15, 96, NULL, '/react/images/performance/poster/concert/sample-past-concert.svg', '실제 판매와 관계없는 개발용 공연', 'PUBLISHED', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- performance_session: 공연 회차
INSERT INTO performance_session (
    session_id, performance_id, starts_at, ends_at, booking_opens_at, booking_closes_at, cancel_closes_at, max_tickets_per_member, status, created_at, updated_at
) VALUES (
    1, 1, DATEADD('SECOND', 2592000, @seed_now), DATEADD('SECOND', 2599200, @seed_now), DATEADD('SECOND', -3456000, @seed_now), DATEADD('SECOND', 2505600, @seed_now), DATEADD('SECOND', 2505600, @seed_now), 2, 'OPEN', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO performance_session (
    session_id, performance_id, starts_at, ends_at, booking_opens_at, booking_closes_at, cancel_closes_at, max_tickets_per_member, status, created_at, updated_at
) VALUES (
    2, 2, DATEADD('SECOND', -864000, @seed_now), DATEADD('SECOND', -856800, @seed_now), DATEADD('SECOND', -3456000, @seed_now), DATEADD('SECOND', -950400, @seed_now), DATEADD('SECOND', -950400, @seed_now), 2, 'COMPLETED', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- 공연 조회용 가상 데이터. 기존 거래 시나리오(공연 1, 2)는 유지한다.
INSERT INTO category (category_id, category_code, category_name, sort_order) VALUES
    (6, 'EXHIBITION', '전시', 6),
    (7, 'FESTIVAL', '축제·레저', 7);

INSERT INTO venue (venue_id, venue_name, region_code, address, description) VALUES
    (2, '스테이지링크 아트홀', 'SEOUL', '서울 마포구 무대길 12', '뮤지컬 전용 대극장'),
    (3, '한강 콘서트홀', 'SEOUL', '서울 영등포구 선율로 28', '강변 산책로와 연결된 콘서트홀'),
    (4, '바다정원 야외무대', 'BUSAN', '부산 수영구 바다정원길 3', '해변 잔디광장 야외무대'),
    (5, '별빛 어린이극장', 'GYEONGGI', '경기 성남시 별빛숲길 7', '어린이 방석과 유모차 보관소 운영'),
    (6, '대학로 작은무대', 'SEOUL', '서울 종로구 극장길 16', '객석과 무대가 가까운 소극장'),
    (7, '개항장 갤러리', 'INCHEON', '인천 중구 그림길 21', '옛 창고를 개조한 기획 전시관'),
    (8, '가온 아트센터', 'DAEJEON', '대전 유성구 가온길 35', '복합문화센터 2층 대공연장'),
    (9, '달빛 미술관', 'DAEGU', '대구 중구 달빛로 18', '미디어 아트 전용 전시관'),
    (10, '서울 서화관', 'SEOUL', '서울 중구 서화길 6', '별관 1층 기획전시실');

INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
    running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_url) VALUES
    (3, 1, 1, 2, 'midnight', '미드나잇 인 서울', 'A MUSICAL LETTER TO THE NIGHT', 140, 20, 96, '서하진, 윤도현우', '막차가 떠난 서울역에서 두 작곡가가 미완성 악보의 주인을 찾아 나선다.', 'PUBLISHED', '/react/images/performance/poster/musical/midnight.png'),
    (4, 1, 4, 3, 'winter', '윈터 심포니', 'AN EVENING WITH THE ORCHESTRA', 110, 15, 96, '한강 필하모닉', '현악 서곡부터 대편성 교향곡까지 겨울의 하루를 연주한다.', 'PUBLISHED', '/react/images/performance/poster/classic/winter.svg'),
    (5, 1, 7, 4, 'picnic', '가든 뮤직 페스티벌', 'SLOW DAYS, GOOD MUSIC', 420, 0, 0, '밴드 모래, 오후세시', '바닷가 잔디밭에서 어쿠스틱과 밴드 라이브를 즐기는 피크닉 공연.', 'PUBLISHED', '/react/images/performance/poster/festival/picnic.svg'),
    (6, 1, 5, 5, 'forest', '반짝이는 숲의 우체국', 'A LITTLE ADVENTURE FOR EVERYONE', 60, 0, 36, '극단 나뭇잎', '길을 잃은 편지를 배달하는 다람쥐와 함께하는 참여형 인형극.', 'PUBLISHED', '/react/images/performance/poster/family/forest.svg'),
    (7, 1, 3, 6, 'letter', '너에게 남긴 편지', 'A SMALL STORY, A LONG MEMORY', 90, 0, 168, '정이안, 김소윤', '문을 닫는 헌책방에서 십 년 전의 편지를 발견한 두 사람의 이야기.', 'PUBLISHED', '/react/images/performance/poster/play/letter.svg'),
    (8, 1, 6, 10, 'chusa', '추사 김정희와 그의 동반자', 'THE ART OF A LIFETIME', 70, 0, 0, NULL, '편지와 서화를 따라 추사와 벗들의 교류를 살펴보는 기획전.', 'PUBLISHED', '/react/images/performance/poster/exhibition/chusa.svg'),
    (9, 1, 6, 9, 'dunhuang', '천년의 봉인을 열다', 'DUNHUANG · A THOUSAND YEARS', 60, 0, 0, NULL, '실크로드의 벽화를 빛과 소리로 재구성한 미디어 전시.', 'PUBLISHED', '/react/images/performance/poster/exhibition/dunhuang.svg'),
    (10, 1, 2, 8, 'echo', '잔향 전국투어 대전', 'ECHO LIVE TOUR', 120, 0, 96, '밴드 잔향', '두 번째 앨범 전곡을 라이브로 선보이는 전국투어 대전 공연.', 'PUBLISHED', '/react/images/performance/poster/concert/echo.svg'),
    (11, 1, 6, 7, 'port', '항구의 시간', 'PORT IN FOCUS', 50, 0, 0, NULL, '서로 다른 세대의 사진가들이 기록한 항구의 아침.', 'PUBLISHED', '/react/images/performance/poster/exhibition/port.svg'),
    (12, 1, 4, 8, 'ballet', '달의 정원', 'MOONLIGHT BALLET', 100, 15, 84, '가온 발레단', '달의 움직임을 일곱 장면으로 그려 낸 창작 발레.', 'PUBLISHED', '/react/images/performance/poster/classic/ballet.svg'),
    (13, 1, 1, 2, 'radio', '라디오 상점', 'ON AIR', 125, 15, 96, '유하람, 최은서', '사연을 수리하는 라디오 상점에서 벌어지는 레트로 뮤지컬.', 'PUBLISHED', '/react/images/performance/poster/musical/radio.svg'),
    (14, 1, 3, 6, 'platform', '플랫폼 7번', 'LAST TRAIN', 95, 0, 156, '극단 일곱', '마지막 열차를 기다리는 승객들의 엇갈린 증언을 좇는 추리극.', 'PUBLISHED', '/react/images/performance/poster/play/platform.svg'),
    (15, 1, 6, 9, 'prism', '색의 파장', 'PRISM', 55, 0, 0, NULL, '관람객의 발걸음에 반응하는 빛의 설치 작품 열두 점.', 'PUBLISHED', '/react/images/performance/poster/exhibition/prism.svg'),
    (16, 1, 5, 5, 'whale', '고래와 작은 별', 'LITTLE STAR', 55, 0, 24, '별빛 그림자극단', '밤하늘을 헤엄치는 고래를 따라가는 그림자 음악극.', 'PUBLISHED', '/react/images/performance/poster/family/whale.svg'),
    (17, 1, 2, 3, 'blue', '블루아워 재즈 나이트', 'BLUE HOUR', 100, 0, 96, '블루아워 퀸텟', '피아노와 색소폰으로 다시 듣는 영화 속 재즈.', 'PUBLISHED', '/react/images/performance/poster/concert/blue.svg'),
    (18, 1, 6, 7, 'paper', '종이로 지은 도시', 'PAPER CITY', 75, 0, 0, NULL, '종이 건축 모형으로 재현한 골목과 광장을 걷는 체험전.', 'PUBLISHED', '/react/images/performance/poster/exhibition/paper.svg'),
    (19, 1, 7, 4, 'wave', '파도 위의 재즈', 'WAVE FEST', 240, 0, 0, '파도 브라스 외 3팀', '해 질 무렵 시작하는 야외 재즈 릴레이.', 'PUBLISHED', '/react/images/performance/poster/festival/wave.svg'),
    (20, 1, 2, 8, 'orbit', '궤도 단독 콘서트', 'ORBIT LIVE', 115, 0, 96, '궤도', '신곡과 어쿠스틱 편곡을 함께 선보이는 소극장 라이브.', 'PUBLISHED', '/react/images/performance/poster/concert/orbit.svg');

-- 2026년 12월 시연 전용. 실제 판매 일정·장소·관람 조건과 무관하다.
-- 장르별 48개(기존 20건 포함). 포스터는 예스24 티켓 장르별 목록과 문화체육관광부 지역축제 목록의 공개 주소.
-- https://ticket.yes24.com/New/Genre/GenreMain.aspx / https://www.mcst.go.kr/kor/s_culture/festival/festivalList.jsp
INSERT INTO venue (venue_id, venue_name, region_code, description)
SELECT 100 + g.genre_no * 10 + r.region_no, r.city || ' ' || g.hall, r.region_code, '지역 투어 시연용 가상 공연장'
FROM (VALUES (1, '드림시어터'), (2, '뮤직아레나'), (3, '예술극장'), (4, '심포니홀'), (5, '어린이문화관'), (6, '아트스페이스')) AS g(genre_no, hall)
CROSS JOIN (VALUES (0, '서울', 'SEOUL'), (1, '부산', 'BUSAN'), (2, '대구', 'DAEGU'), (3, '인천', 'INCHEON'),
                   (4, '대전', 'DAEJEON'), (5, '광주', 'GWANGJU'), (6, '경기', 'GYEONGGI'), (7, '제주', 'JEJU')) AS r(region_no, city, region_code);

INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES
    (170, '강남아이즈 미디어 윈터페스타 행사장', 'SEOUL', '시연용 행사장'),
    (171, '울산 성남동 눈꽃축제 행사장', 'ULSAN', '시연용 행사장'),
    (172, '대천겨울바다사랑축제 행사장', 'CHUNGNAM', '시연용 행사장'),
    (173, '한강페스티벌 행사장', 'SEOUL', '시연용 행사장'),
    (174, '청계천의 빛 행사장', 'SEOUL', '시연용 행사장'),
    (175, '서울라이트 DDP 겨울 행사장', 'SEOUL', '시연용 행사장'),
    (176, '함평 겨울빛축제 행사장', 'JEONNAM', '시연용 행사장'),
    (177, '운정호수공원 불꽃축제 행사장', 'GYEONGGI', '시연용 행사장'),
    (178, '정미년 해맞이 행사 with 주문진 도깨비 불꽃 축제 행사장', 'GANGWON', '시연용 행사장'),
    (179, '전주제야축제 행사장', 'JEONBUK', '시연용 행사장'),
    (180, '서천 마량진항 해넘이 해돋이 행사장', 'CHUNGNAM', '시연용 행사장'),
    (181, '카운트다운 부산 행사장', 'BUSAN', '시연용 행사장'),
    (182, '수성빛예술제 행사장', 'DAEGU', '시연용 행사장'),
    (183, '서울라이트 광화문 행사장', 'SEOUL', '시연용 행사장'),
    (184, '해운대 빛축제 행사장', 'BUSAN', '시연용 행사장'),
    (185, '광복로 겨울빛 트리축제 행사장', 'BUSAN', '시연용 행사장'),
    (186, '서울빛초롱축제 행사장', 'SEOUL', '시연용 행사장'),
    (187, '얼음나라화천 산천어축제 행사장', 'GANGWON', '시연용 행사장'),
    (188, '평창송어축제 행사장', 'GANGWON', '시연용 행사장'),
    (189, '포천백운계곡 동장군축제 행사장', 'GYEONGGI', '시연용 행사장'),
    (190, '온천천 빛축제 행사장', 'BUSAN', '시연용 행사장'),
    (191, '철원 한탄강 얼음트레킹 축제 행사장', 'GANGWON', '시연용 행사장'),
    (192, '양평빙송어축제 행사장', 'GYEONGGI', '시연용 행사장');

-- 작품별 지역 투어를 구성하고 축제는 1차·2차 입장권으로 구분한다.
INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
    running_minutes, intermission_minutes, min_age_months, poster_url, description, status)
SELECT p.pid, 1, p.genre_no, v.venue_id, 'dec-' || p.pid,
       p.work_title || ' · ' || CASE WHEN p.genre_no = 7 THEN CASE WHEN p.seq < 23 THEN '1차' ELSE '2차' END
                                   ELSE SUBSTRING(v.venue_name, 1, 2) END,
       'DECEMBER · ' || p.work_title, p.minutes_total, CASE WHEN p.minutes_total >= 110 THEN 15 ELSE 0 END,
       p.age_months, p.poster, '시연용 일정입니다. 실제 행사 장소와 기간, 관람 조건은 주최사 공지를 확인해 주세요.', 'PUBLISHED'
FROM (
    SELECT 1000 + a.genre_no * 100 + a.seq AS pid, a.*,
           CASE WHEN a.genre_no = 7 THEN 170 + a.work_no
                ELSE 100 + a.genre_no * 10 + MOD(a.seq + 3 * FLOOR(a.seq / 16.0), 8) END AS hall_id
    FROM (
        SELECT w.*, c.minutes_total, c.age_months, c.extra_count, w.work_no + t.leg * c.work_count AS seq
        FROM (VALUES
            (1, 0, '풍월주', '/react/images/performance/poster/musical/001.jpg'),
            (1, 1, '앨런튜링', '/react/images/performance/poster/musical/002.jpg'),
            (1, 2, '얼음나무 숲', '/react/images/performance/poster/musical/003.jpg'),
            (1, 3, '로미오와 줄리엣', '/react/images/performance/poster/musical/004.jpg'),
            (1, 4, '렛미플라이', '/react/images/performance/poster/musical/005.jpg'),
            (1, 5, '두 도시 이야기', '/react/images/performance/poster/musical/006.jpg'),
            (1, 6, '인간실격 사양 편', '/react/images/performance/poster/musical/007.jpg'),
            (1, 7, '샤이닝', '/react/images/performance/poster/musical/008.jpg'),
            (1, 8, '윌리엄과 윌리엄의 윌리엄들', '/react/images/performance/poster/musical/009.jpg'),
            (1, 9, '이상한 변호사 우영우', '/react/images/performance/poster/musical/010.jpg'),
            (1, 10, '마하고니', '/react/images/performance/poster/musical/011.jpg'),
            (1, 11, '드리머스', '/react/images/performance/poster/musical/012.jpg'),
            (1, 12, '비도크', '/react/images/performance/poster/musical/013.jpg'),
            (1, 13, '바람으로의 여행', '/react/images/performance/poster/musical/014.jpg'),
            (1, 14, '써니텐', '/react/images/performance/poster/musical/015.jpg'),
            (1, 15, '크리스마스 캐럴', '/react/images/performance/poster/musical/016.jpg'),
            (2, 0, '사이먼 도미닉 〈SIMON SAYS〉', '/react/images/performance/poster/concert/001.jpg'),
            (2, 1, 'Cho Q May 〈Starlight Map〉', '/react/images/performance/poster/concert/002.jpg'),
            (2, 2, '하동균 〈AFTERGLOW〉', '/react/images/performance/poster/concert/003.png'),
            (2, 3, '마이 보이즈 콘서트', '/react/images/performance/poster/concert/004.jpg'),
            (2, 4, '새울 〈Steal The Dawn〉', '/react/images/performance/poster/concert/005.jpg'),
            (2, 5, '장한음 팬콘서트', '/react/images/performance/poster/concert/006.jpg'),
            (2, 6, '미나미 〈Timesick Traveler〉', '/react/images/performance/poster/concert/007.jpg'),
            (2, 7, '김나영 〈Na〉', '/react/images/performance/poster/concert/008.jpg'),
            (2, 8, '임한별 〈크리스마스타〉', '/react/images/performance/poster/concert/009.jpg'),
            (2, 9, '카와사키 타카야 라이브', '/react/images/performance/poster/concert/010.jpg'),
            (2, 10, 'TIOT 팬미팅', '/react/images/performance/poster/concert/011.jpg'),
            (2, 11, '나상현씨밴드 〈Yearbook〉', '/react/images/performance/poster/concert/012.jpg'),
            (2, 12, '너드커넥션', '/react/images/performance/poster/concert/013.jpg'),
            (2, 13, '체리필터 연말 콘서트', '/react/images/performance/poster/concert/014.jpg'),
            (2, 14, '정준일 × 신인류', '/react/images/performance/poster/concert/015.jpg'),
            (2, 15, '서인국 〈TWO SIDES〉', '/react/images/performance/poster/concert/016.jpg'),
            (3, 0, '음악극 설강화', '/react/images/performance/poster/play/001.jpg'),
            (3, 1, '두 번째 아이', '/react/images/performance/poster/play/002.jpg'),
            (3, 2, '슛 더 크로우', '/react/images/performance/poster/play/003.jpg'),
            (3, 3, '포쉬', '/react/images/performance/poster/play/004.jpg'),
            (3, 4, '바닷마을 다이어리', '/react/images/performance/poster/play/005.jpg'),
            (3, 5, '안녕, 피터팬', '/react/images/performance/poster/play/006.jpg'),
            (3, 6, '인트라 무로스', '/react/images/performance/poster/play/007.jpg'),
            (3, 7, '꽃의 비밀', '/react/images/performance/poster/play/008.jpg'),
            (3, 8, '오픈 더 도어', '/react/images/performance/poster/play/009.jpg'),
            (3, 9, '돌고돌아, 도라희', '/react/images/performance/poster/play/010.jpg'),
            (3, 10, 'NEW 오! 나의 귀신님', '/react/images/performance/poster/play/011.jpg'),
            (3, 11, '701호', '/react/images/performance/poster/play/012.jpg'),
            (3, 12, '오마이갓', '/react/images/performance/poster/play/013.jpg'),
            (3, 13, '비누향기', '/react/images/performance/poster/play/014.jpg'),
            (3, 14, '연모', '/react/images/performance/poster/play/015.jpg'),
            (3, 15, '조각', '/react/images/performance/poster/play/016.jpg'),
            (4, 0, '강남합창단 〈Winter Wonderland〉', '/react/images/performance/poster/classic/001.jpg'),
            (4, 1, '앙상블 쉼표 정기연주회', '/react/images/performance/poster/classic/002.jpg'),
            (4, 2, '필하모닉스 내한공연', '/react/images/performance/poster/classic/003.jpg'),
            (4, 3, '박혜현의 모차르트 소나타', '/react/images/performance/poster/classic/004.jpg'),
            (4, 4, 'KBS교향악단 〈합창〉', '/react/images/performance/poster/classic/005.jpg'),
            (4, 5, '발레 호두까기인형', '/react/images/performance/poster/classic/006.jpg'),
            (4, 6, '조수미와 빈 요한 슈트라우스 오케스트라', '/react/images/performance/poster/classic/007.jpg'),
            (4, 7, '손세혁 피아노 독주회', '/react/images/performance/poster/classic/008.jpg'),
            (4, 8, '바로크 in 모던', '/react/images/performance/poster/classic/009.jpg'),
            (4, 9, '장희재 비올라 독주회', '/react/images/performance/poster/classic/010.jpg'),
            (4, 10, '김선욱 베토벤 소나타', '/react/images/performance/poster/classic/011.jpg'),
            (4, 11, '김규연 〈환상 속 원형〉', '/react/images/performance/poster/classic/012.jpg'),
            (4, 12, '차이코프스키와 라흐마니노프', '/react/images/performance/poster/classic/013.jpg'),
            (4, 13, '박정로 피아노 독주회', '/react/images/performance/poster/classic/014.jpg'),
            (4, 14, '라 플루티시모 크리스마스 이야기', '/react/images/performance/poster/classic/015.jpg'),
            (4, 15, '소프라노 이정민 독창회', '/react/images/performance/poster/classic/016.jpg'),
            (5, 0, '인싸가족', '/react/images/performance/poster/family/001.jpg'),
            (5, 1, '성냥팔이소녀', '/react/images/performance/poster/family/002.jpg'),
            (5, 2, '오즈의 마법사', '/react/images/performance/poster/family/003.jpg'),
            (5, 3, '리얼공룡쇼 다이노', '/react/images/performance/poster/family/004.jpg'),
            (5, 4, '산타클로스', '/react/images/performance/poster/family/005.jpg'),
            (5, 5, '어린이 마술쇼', '/react/images/performance/poster/family/006.jpg'),
            (5, 6, '돼지책', '/react/images/performance/poster/family/007.jpg'),
            (5, 7, '슈퍼윙스', '/react/images/performance/poster/family/008.jpg'),
            (5, 8, '버블J의 스노우쇼', '/react/images/performance/poster/family/009.jpg'),
            (5, 9, '빨간모자', '/react/images/performance/poster/family/010.jpg'),
            (5, 10, '산타와 루돌프', '/react/images/performance/poster/family/011.jpg'),
            (5, 11, '사랑의 하츄핑 고래보석의 전설', '/react/images/performance/poster/family/012.jpg'),
            (5, 12, '콧구멍을 후비면', '/react/images/performance/poster/family/013.jpg'),
            (5, 13, '스크루지의 크리스마스 캐롤', '/react/images/performance/poster/family/014.jpg'),
            (5, 14, '사라진 모래상자', '/react/images/performance/poster/family/015.jpg'),
            (5, 15, '라푼젤', '/react/images/performance/poster/family/016.jpg'),
            (6, 0, '헌토피아 헌트 슬로넴', '/react/images/performance/poster/exhibition/001.jpg'),
            (6, 1, '봉주르, 장자크 상페', '/react/images/performance/poster/exhibition/002.jpg'),
            (6, 2, '장-미셸 오토니엘 〈사랑 안의 미로〉', '/react/images/performance/poster/exhibition/003.jpg'),
            (6, 3, '진격의 거인展 FINAL', '/react/images/performance/poster/exhibition/004.jpg'),
            (6, 4, '김용빈 사진전 Belle Epoque', '/react/images/performance/poster/exhibition/005.jpg'),
            (6, 5, '꽃을 사랑한 화가 미셸 앙리', '/react/images/performance/poster/exhibition/006.jpg'),
            (6, 6, '만 레이와 외젠 앗제 사진전', '/react/images/performance/poster/exhibition/007.jpg'),
            (6, 7, '조선시대 성시도, 다시 깨어나다', '/react/images/performance/poster/exhibition/008.jpg'),
            (6, 8, '뱅크시 사진전', '/react/images/performance/poster/exhibition/009.jpg'),
            (6, 9, '주술회전展', '/react/images/performance/poster/exhibition/010.jpg'),
            (6, 10, '백제문화전당 〈빛으로 잇는 시간〉', '/react/images/performance/poster/exhibition/011.jpg'),
            (7, 0, '강남아이즈 미디어 윈터페스타', '/react/images/performance/poster/festival/001.jpg'),
            (7, 1, '울산 성남동 눈꽃축제', '/react/images/performance/poster/festival/002.jpg'),
            (7, 2, '대천겨울바다사랑축제', '/react/images/performance/poster/festival/003.jpg'),
            (7, 3, '한강페스티벌', '/react/images/performance/poster/festival/004.jpg'),
            (7, 4, '청계천의 빛', '/react/images/performance/poster/festival/005.jpg'),
            (7, 5, '서울라이트 DDP 겨울', '/react/images/performance/poster/festival/006.png'),
            (7, 6, '함평 겨울빛축제', '/react/images/performance/poster/festival/007.jpg'),
            (7, 7, '운정호수공원 불꽃축제', '/react/images/performance/poster/festival/008.jpg'),
            (7, 8, '정미년 해맞이 행사 with 주문진 도깨비 불꽃 축제', '/react/images/performance/poster/festival/009.jpg'),
            (7, 9, '전주제야축제', '/react/images/performance/poster/festival/010.jpg'),
            (7, 10, '서천 마량진항 해넘이 해돋이 행사', '/react/images/performance/poster/festival/011.jpg'),
            (7, 11, '카운트다운 부산', '/react/images/performance/poster/festival/012.png'),
            (7, 12, '수성빛예술제', '/react/images/performance/poster/festival/013.jpg'),
            (7, 13, '서울라이트 광화문', '/react/images/performance/poster/festival/014.png'),
            (7, 14, '해운대 빛축제', '/react/images/performance/poster/festival/015.jpg'),
            (7, 15, '광복로 겨울빛 트리축제', '/react/images/performance/poster/festival/016.jpg'),
            (7, 16, '서울빛초롱축제', '/react/images/performance/poster/festival/017.jpg'),
            (7, 17, '얼음나라화천 산천어축제', '/react/images/performance/poster/festival/018.jpg'),
            (7, 18, '평창송어축제', '/react/images/performance/poster/festival/019.jpg'),
            (7, 19, '포천백운계곡 동장군축제', '/react/images/performance/poster/festival/020.jpg'),
            (7, 20, '온천천 빛축제', '/react/images/performance/poster/festival/021.jpg'),
            (7, 21, '철원 한탄강 얼음트레킹 축제', '/react/images/performance/poster/festival/022.jpg'),
            (7, 22, '양평빙송어축제', '/react/images/performance/poster/festival/023.jpg')
        ) AS w(genre_no, work_no, work_title, poster)
        JOIN (VALUES (1, 16, 45, 140, 96), (2, 16, 44, 120, 96), (3, 16, 46, 95, 156),
                     (4, 16, 46, 110, 84), (5, 16, 46, 60, 36), (6, 11, 43, 75, 0), (7, 23, 46, 180, 0))
             AS c(genre_no, work_count, extra_count, minutes_total, age_months) ON c.genre_no = w.genre_no
        CROSS JOIN (VALUES (0), (1), (2), (3)) AS t(leg)
    ) AS a WHERE a.seq < a.extra_count
) AS p JOIN venue v ON v.venue_id = p.hall_id;

-- 한국 시각 12월 17~31일. 기존 거래용 1·2번 회차는 그대로 둔다.
-- 기존 창작 공연은 3일씩, 투어와 축제는 2일씩 편성한다. 시간은 UTC로 저장한다.
INSERT INTO performance_session (session_id, performance_id, starts_at, ends_at, booking_opens_at,
    booking_closes_at, cancel_closes_at, max_tickets_per_member, status)
SELECT sid, pid, show_time, DATEADD('MINUTE', duration_min, show_time), open_time,
       DATEADD('HOUR', -1, show_time), DATEADD('DAY', -1, show_time), 2, 'OPEN'
FROM (
    SELECT pid * 3 + slot.n AS sid, pid, duration_min,
           DATEADD('MINUTE', start_min, DATEADD('DAY', day_no + slot.n, TIMESTAMP '2026-12-17 00:00:00')) AS show_time,
           DATEADD('HOUR', MOD(pid, 4) * 2, DATEADD('DAY',
               CASE WHEN day_no < 4 OR MOD(pid, 3) = 0 THEN -10
                    ELSE day_no - 2 - MOD(pid, 3) END, TIMESTAMP '2026-12-17 02:00:00')) AS open_time
    FROM (
        SELECT p.performance_id AS pid, p.running_minutes AS duration_min,
               CASE WHEN p.performance_id < 1000 THEN
                         CASE WHEN p.performance_id <= 9 THEN 6 WHEN p.performance_id <= 11 THEN 0
                              WHEN p.performance_id <= 17 THEN 3 ELSE 11 END
                    WHEN p.category_id = 7 THEN MOD(p.venue_id, 6) + CASE WHEN p.performance_id >= 1723 THEN 8 ELSE 0 END
                    ELSE FLOOR(FLOOR(MOD(p.performance_id, 100) / 8.0) * 2.5) + MOD(p.venue_id, 2) END AS day_no,
               CASE p.category_id WHEN 5 THEN 120 WHEN 6 THEN 60 WHEN 7 THEN 240 ELSE 600 END
                   + MOD(p.performance_id, 3) * 30 AS start_min
        FROM performance p
        WHERE p.performance_id BETWEEN 3 AND 20 OR p.performance_id BETWEEN 1100 AND 1745
    ) AS dateset
    CROSS JOIN (VALUES (0), (1), (2)) AS slot(n)
    WHERE pid < 1000 OR slot.n < 2
) AS schedule;

-- seat_grade: 판매 좌석 등급
INSERT INTO seat_grade (
    grade_id, performance_id, grade_name, sort_order, status, created_at, updated_at
) VALUES (
    1, 1, 'R석', 1, 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO seat_grade (
    grade_id, performance_id, grade_name, sort_order, status, created_at, updated_at
) VALUES (
    2, 2, 'R석', 1, 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- discount_rule: 공연 할인 정책
INSERT INTO discount_rule (
    discount_id, performance_id, discount_name, discount_type, rate_pct, fixed_amount, valid_from, valid_until, status, created_at, updated_at
) VALUES (
    1, 1, '개발용 사전 예매 10%', 'RATE', 10, NULL, DATEADD('SECOND', -3456000, @seed_now), DATEADD('SECOND', 864000, @seed_now), 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO discount_rule (
    discount_id, performance_id, discount_name, discount_type, rate_pct, fixed_amount, valid_from, valid_until, status, created_at, updated_at
) VALUES (
    2, 1, '개발용 정액 할인', 'FIXED', NULL, 5000, DATEADD('SECOND', -3456000, @seed_now), DATEADD('SECOND', 864000, @seed_now), 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- transfer_policy: 공식 양도 정책
INSERT INTO transfer_policy (
    policy_id, performance_id, policy_version, allow_free, allow_paid, allow_designated, max_transfer_count, opens_at, closes_at, reissue_fee_amount, buyer_fee_amount, seller_fee_amount, status, created_at, updated_at
) VALUES (
    1, 1, 1, 'Y', 'Y', 'Y', 2, DATEADD('SECOND', -3456000, @seed_now), DATEADD('SECOND', 2505600, @seed_now), 500, 500, 1000, 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO transfer_policy (
    policy_id, performance_id, policy_version, allow_free, allow_paid, allow_designated, max_transfer_count, opens_at, closes_at, reissue_fee_amount, buyer_fee_amount, seller_fee_amount, status, created_at, updated_at
) VALUES (
    2, 2, 1, 'Y', 'Y', 'Y', 1, DATEADD('SECOND', -3456000, @seed_now), DATEADD('SECOND', -950400, @seed_now), 0, 0, 0, 'RETIRED', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- cancellation_policy: 취소 정책
INSERT INTO cancellation_policy (
    policy_id, performance_id, policy_version, same_day_free, effective_from, status, created_at, updated_at
) VALUES (
    1, 1, 1, 'Y', DATEADD('SECOND', -4320000, @seed_now), 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO cancellation_policy (
    policy_id, performance_id, policy_version, same_day_free, effective_from, status, created_at, updated_at
) VALUES (
    2, 2, 1, 'Y', DATEADD('SECOND', -4320000, @seed_now), 'ACTIVE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- wishlist: 관심 공연
INSERT INTO wishlist (
    wishlist_id, member_id, performance_id, created_at
) VALUES (
    1, 4, 1, DATEADD('SECOND', -172800, @seed_now)
);
INSERT INTO wishlist (
    wishlist_id, member_id, performance_id, created_at
) VALUES (
    2, 5, 1, DATEADD('SECOND', -172800, @seed_now)
);

-- promotion_performance: 프로모션 대상 공연
INSERT INTO promotion_performance (
    promotion_performance_id, promotion_id, performance_id, created_at
) VALUES (
    1, 1, 1, DATEADD('SECOND', -5184000, @seed_now)
);

-- session_price: 회차별 판매가격
INSERT INTO session_price (
    price_id, session_id, grade_id, base_amount, created_at, updated_at
) VALUES (
    1, 1, 1, 80000, DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO session_price (
    price_id, session_id, grade_id, base_amount, created_at, updated_at
) VALUES (
    2, 2, 2, 80000, DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- reservation: 예매 주문
INSERT INTO reservation (
    reservation_id, reservation_no, member_id, session_id, cancel_policy_id, status, hold_expires_at, confirmed_at, created_at, updated_at, idempotency_key
) VALUES (
    1, 'DEV-R-0001', 3, 1, 1, 'CONFIRMED', DATEADD('SECOND', -431700, @seed_now), DATEADD('SECOND', -431880, @seed_now), DATEADD('SECOND', -432000, @seed_now), DATEADD('SECOND', -431880, @seed_now), 'dev-reservation-1'
);
INSERT INTO reservation (
    reservation_id, reservation_no, member_id, session_id, cancel_policy_id, status, hold_expires_at, confirmed_at, created_at, updated_at, idempotency_key
) VALUES (
    2, 'DEV-R-0002', 5, 1, 1, 'CONFIRMED', DATEADD('SECOND', -431100, @seed_now), DATEADD('SECOND', -431280, @seed_now), DATEADD('SECOND', -431400, @seed_now), DATEADD('SECOND', -431280, @seed_now), 'dev-reservation-2'
);
INSERT INTO reservation (
    reservation_id, reservation_no, member_id, session_id, cancel_policy_id, status, hold_expires_at, confirmed_at, created_at, updated_at, idempotency_key
) VALUES (
    3, 'DEV-R-0003', 5, 1, 1, 'PENDING', DATEADD('SECOND', 240, @seed_now), NULL, DATEADD('SECOND', -60, @seed_now), DATEADD('SECOND', -60, @seed_now), 'dev-reservation-3'
);
INSERT INTO reservation (
    reservation_id, reservation_no, member_id, session_id, cancel_policy_id, status, hold_expires_at, confirmed_at, created_at, updated_at, idempotency_key
) VALUES (
    4, 'DEV-R-0004', 6, 1, 1, 'CANCELLED', DATEADD('SECOND', -1295700, @seed_now), DATEADD('SECOND', -1295880, @seed_now), DATEADD('SECOND', -1296000, @seed_now), DATEADD('SECOND', -863940, @seed_now), 'dev-reservation-4'
);
INSERT INTO reservation (
    reservation_id, reservation_no, member_id, session_id, cancel_policy_id, status, hold_expires_at, confirmed_at, created_at, updated_at, idempotency_key
) VALUES (
    5, 'DEV-R-0005', 6, 1, 1, 'EXPIRED', DATEADD('SECOND', -172500, @seed_now), NULL, DATEADD('SECOND', -172800, @seed_now), DATEADD('SECOND', -172500, @seed_now), 'dev-reservation-5'
);
INSERT INTO reservation (
    reservation_id, reservation_no, member_id, session_id, cancel_policy_id, status, hold_expires_at, confirmed_at, created_at, updated_at, idempotency_key
) VALUES (
    6, 'DEV-R-0006', 3, 2, 2, 'CONFIRMED', DATEADD('SECOND', -1727700, @seed_now), DATEADD('SECOND', -1727880, @seed_now), DATEADD('SECOND', -1728000, @seed_now), DATEADD('SECOND', -1727880, @seed_now), 'dev-reservation-6'
);

-- cancellation_fee_rule: 기간별 취소 수수료 규칙
INSERT INTO cancellation_fee_rule (
    rule_id, policy_id, days_before_min, days_before_max, fee_type, fee_rate_pct, fee_fixed_amount, created_at, updated_at
) VALUES (
    11, 1, 0, 9, 'FIXED', NULL, 5000, DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO cancellation_fee_rule (
    rule_id, policy_id, days_before_min, days_before_max, fee_type, fee_rate_pct, fee_fixed_amount, created_at, updated_at
) VALUES (
    12, 1, 10, NULL, 'RATE', 0, NULL, DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO cancellation_fee_rule (
    rule_id, policy_id, days_before_min, days_before_max, fee_type, fee_rate_pct, fee_fixed_amount, created_at, updated_at
) VALUES (
    21, 2, 0, 9, 'FIXED', NULL, 5000, DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO cancellation_fee_rule (
    rule_id, policy_id, days_before_min, days_before_max, fee_type, fee_rate_pct, fee_fixed_amount, created_at, updated_at
) VALUES (
    22, 2, 10, NULL, 'RATE', 0, NULL, DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- notice: 공지사항
INSERT INTO notice (
    notice_id, performance_id, session_id, author_id, title, content, status, published_at, created_at, updated_at
) VALUES (
    1, 1, NULL, 2, '샘플 공연 관람 안내', '예매·양도·입장 기능 개발용 공지입니다.', 'PUBLISHED', DATEADD('SECOND', -864000, @seed_now), DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- session_seat: 회차별 판매 좌석
INSERT INTO session_seat (
    session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
) VALUES (
    1, 1, 1, 1, 'SOLD', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO session_seat (
    session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
) VALUES (
    2, 1, 2, 1, 'SOLD', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO session_seat (
    session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
) VALUES (
    3, 1, 3, 1, 'HELD', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO session_seat (
    session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
) VALUES (
    4, 1, 4, 1, 'AVAILABLE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO session_seat (
    session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
) VALUES (
    5, 1, 5, 1, 'AVAILABLE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO session_seat (
    session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
) VALUES (
    6, 1, 6, 1, 'SOLD', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO session_seat (
    session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
) VALUES (
    7, 1, 7, 1, 'AVAILABLE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO session_seat (
    session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
) VALUES (
    8, 1, 8, 1, 'BLOCKED', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO session_seat (
    session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
) VALUES (
    9, 2, 9, 2, 'SOLD', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO session_seat (
    session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
) VALUES (
    10, 2, 10, 2, 'AVAILABLE', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);

-- reservation_item: 예매 상세
INSERT INTO reservation_item (
    reservation_item_id, reservation_id, session_seat_id, discount_id, face_amount, discount_amount, booking_fee_amount, status, created_at, updated_at
) VALUES (
    1, 1, 1, NULL, 80000, 0, 0, 'VALID', DATEADD('SECOND', -432000, @seed_now), DATEADD('SECOND', -431880, @seed_now)
);
INSERT INTO reservation_item (
    reservation_item_id, reservation_id, session_seat_id, discount_id, face_amount, discount_amount, booking_fee_amount, status, created_at, updated_at
) VALUES (
    2, 1, 2, 1, 80000, 8000, 0, 'VALID', DATEADD('SECOND', -432000, @seed_now), DATEADD('SECOND', -431880, @seed_now)
);
INSERT INTO reservation_item (
    reservation_item_id, reservation_id, session_seat_id, discount_id, face_amount, discount_amount, booking_fee_amount, status, created_at, updated_at
) VALUES (
    3, 2, 6, NULL, 80000, 0, 0, 'VALID', DATEADD('SECOND', -431400, @seed_now), DATEADD('SECOND', -431280, @seed_now)
);
INSERT INTO reservation_item (
    reservation_item_id, reservation_id, session_seat_id, discount_id, face_amount, discount_amount, booking_fee_amount, status, created_at, updated_at
) VALUES (
    4, 3, 3, NULL, 80000, 0, 0, 'PENDING', DATEADD('SECOND', -60, @seed_now), DATEADD('SECOND', -60, @seed_now)
);
INSERT INTO reservation_item (
    reservation_item_id, reservation_id, session_seat_id, discount_id, face_amount, discount_amount, booking_fee_amount, status, created_at, updated_at
) VALUES (
    5, 4, 4, NULL, 80000, 0, 1000, 'CANCELLED', DATEADD('SECOND', -1296000, @seed_now), DATEADD('SECOND', -863940, @seed_now)
);
INSERT INTO reservation_item (
    reservation_item_id, reservation_id, session_seat_id, discount_id, face_amount, discount_amount, booking_fee_amount, status, created_at, updated_at
) VALUES (
    6, 5, 5, NULL, 80000, 0, 0, 'EXPIRED', DATEADD('SECOND', -172800, @seed_now), DATEADD('SECOND', -172500, @seed_now)
);
INSERT INTO reservation_item (
    reservation_item_id, reservation_id, session_seat_id, discount_id, face_amount, discount_amount, booking_fee_amount, status, created_at, updated_at
) VALUES (
    7, 6, 9, NULL, 80000, 0, 0, 'VALID', DATEADD('SECOND', -1728000, @seed_now), DATEADD('SECOND', -1727880, @seed_now)
);

-- ticket: 티켓 및 현재 소유권
INSERT INTO ticket (
    ticket_id, ticket_no, reservation_item_id, owner_member_id, status, issued_at, used_at, updated_at
) VALUES (
    1, 'DEV-T-0001', 1, 4, 'ACTIVE', DATEADD('SECOND', -431880, @seed_now), NULL, DATEADD('SECOND', -86400, @seed_now)
);
INSERT INTO ticket (
    ticket_id, ticket_no, reservation_item_id, owner_member_id, status, issued_at, used_at, updated_at
) VALUES (
    2, 'DEV-T-0002', 2, 3, 'LOCKED', DATEADD('SECOND', -431880, @seed_now), NULL, DATEADD('SECOND', -86400, @seed_now)
);
INSERT INTO ticket (
    ticket_id, ticket_no, reservation_item_id, owner_member_id, status, issued_at, used_at, updated_at
) VALUES (
    3, 'DEV-T-0003', 3, 5, 'LOCKED', DATEADD('SECOND', -431280, @seed_now), NULL, DATEADD('SECOND', -86400, @seed_now)
);
INSERT INTO ticket (
    ticket_id, ticket_no, reservation_item_id, owner_member_id, status, issued_at, used_at, updated_at
) VALUES (
    4, 'DEV-T-0004', 5, 6, 'VOID', DATEADD('SECOND', -1295880, @seed_now), NULL, DATEADD('SECOND', -863940, @seed_now)
);
INSERT INTO ticket (
    ticket_id, ticket_no, reservation_item_id, owner_member_id, status, issued_at, used_at, updated_at
) VALUES (
    5, 'DEV-T-0005', 7, 3, 'USED', DATEADD('SECOND', -1727880, @seed_now), DATEADD('SECOND', -864000, @seed_now), DATEADD('SECOND', -864000, @seed_now)
);

-- ticket_access_code: 티켓 입장 인증정보
INSERT INTO ticket_access_code (
    access_code_id, ticket_id, code_version, token_hash, status, issued_at, revoked_at, used_at
) VALUES (
    1, 1, 1, 'f44fd4202cf5b6aee1cf19eeba90c2d78c85ddc3a971bdce5c8136b100e5d6dd', 'REVOKED', DATEADD('SECOND', -431880, @seed_now), DATEADD('SECOND', -86400, @seed_now), NULL
);
INSERT INTO ticket_access_code (
    access_code_id, ticket_id, code_version, token_hash, status, issued_at, revoked_at, used_at
) VALUES (
    2, 1, 2, '2939ecce0750696ab9136ae2c2a21f6d623774822d7447987f080ab3bbc521d1', 'ACTIVE', DATEADD('SECOND', -86400, @seed_now), NULL, NULL
);
INSERT INTO ticket_access_code (
    access_code_id, ticket_id, code_version, token_hash, status, issued_at, revoked_at, used_at
) VALUES (
    3, 2, 1, '08236b8ed24b34e2afde2e3e468c448763bab8ff27b931602fffd5a354c51afa', 'ACTIVE', DATEADD('SECOND', -431880, @seed_now), NULL, NULL
);
INSERT INTO ticket_access_code (
    access_code_id, ticket_id, code_version, token_hash, status, issued_at, revoked_at, used_at
) VALUES (
    4, 3, 1, '9ef51c6ef91e94ebbd99246cddda5e013f4dc13ad6ea758f60c98a720a56c0c9', 'ACTIVE', DATEADD('SECOND', -431280, @seed_now), NULL, NULL
);
INSERT INTO ticket_access_code (
    access_code_id, ticket_id, code_version, token_hash, status, issued_at, revoked_at, used_at
) VALUES (
    5, 4, 1, '121b5b7e747f3f6b17ccad91fee0eeb75b5bd8244c7f2ab9c48199c8b42ef636', 'REVOKED', DATEADD('SECOND', -1295880, @seed_now), DATEADD('SECOND', -863940, @seed_now), NULL
);
INSERT INTO ticket_access_code (
    access_code_id, ticket_id, code_version, token_hash, status, issued_at, revoked_at, used_at
) VALUES (
    6, 5, 1, '89c0e2a715e88832df768f26c043623ff96c9dff9dfa89209859bece68150a46', 'USED', DATEADD('SECOND', -1727880, @seed_now), NULL, DATEADD('SECOND', -864000, @seed_now)
);

-- transfer_listing: 공식 양도 등록
INSERT INTO transfer_listing (
    listing_id, ticket_id, seller_id, policy_id, matching_type, designated_member_id, price_cap_amount, asking_price, status, expires_at, created_at, updated_at
) VALUES (
    1, 1, 3, 1, 'PUBLIC', NULL, 80000, 70000, 'CLOSED', DATEADD('SECOND', -84600, @seed_now), DATEADD('SECOND', -172800, @seed_now), DATEADD('SECOND', -86400, @seed_now)
);
INSERT INTO transfer_listing (
    listing_id, ticket_id, seller_id, policy_id, matching_type, designated_member_id, price_cap_amount, asking_price, status, expires_at, created_at, updated_at
) VALUES (
    2, 2, 3, 1, 'PUBLIC', NULL, 72000, 60000, 'OPEN', DATEADD('SECOND', 86400, @seed_now), DATEADD('SECOND', -1800, @seed_now), DATEADD('SECOND', -1800, @seed_now)
);
INSERT INTO transfer_listing (
    listing_id, ticket_id, seller_id, policy_id, matching_type, designated_member_id, price_cap_amount, asking_price, status, expires_at, created_at, updated_at
) VALUES (
    3, 3, 5, 1, 'DESIGNATED', 3, 80000, 50000, 'LOCKED', DATEADD('SECOND', 86400, @seed_now), DATEADD('SECOND', -1200, @seed_now), DATEADD('SECOND', -1200, @seed_now)
);

-- review: 관람 후기
INSERT INTO review (
    review_id, ticket_id, rating, title, content, status, created_at, updated_at
) VALUES (
    1, 5, 5, '관람 완료 후기', '사용 완료된 티켓에 연결된 개발용 후기입니다.', 'PUBLISHED', DATEADD('SECOND', -777600, @seed_now), DATEADD('SECOND', -777600, @seed_now)
);

-- transfer_order: 공식 양도 주문
INSERT INTO transfer_order (
    transfer_order_id, order_no, listing_id, buyer_id, sale_amount, buyer_fee_amount, seller_fee_amount, reissue_fee_amount, status, expires_at, accepted_at, completed_at, created_at, updated_at, idempotency_key
) VALUES (
    1, 'DEV-O-0001', 1, 4, 70000, 500, 1000, 500, 'COMPLETED', DATEADD('SECOND', -85200, @seed_now), NULL, DATEADD('SECOND', -86400, @seed_now), DATEADD('SECOND', -86700, @seed_now), DATEADD('SECOND', -86400, @seed_now), 'dev-transfer-1'
);
INSERT INTO transfer_order (
    transfer_order_id, order_no, listing_id, buyer_id, sale_amount, buyer_fee_amount, seller_fee_amount, reissue_fee_amount, status, expires_at, accepted_at, completed_at, created_at, updated_at, idempotency_key
) VALUES (
    2, 'DEV-O-0002', 3, 3, 50000, 500, 1000, 500, 'PENDING_ACCEPTANCE', DATEADD('SECOND', 86400, @seed_now), NULL, NULL, DATEADD('SECOND', -1200, @seed_now), DATEADD('SECOND', -1200, @seed_now), 'dev-transfer-2'
);

-- ticket_transfer_history: 티켓 소유권 이전 이력
INSERT INTO ticket_transfer_history (
    event_id, transfer_order_id, ticket_id, from_member_id, to_member_id, old_access_code_id, new_access_code_id, occurred_at
) VALUES (
    1, 1, 1, 3, 4, 1, 2, DATEADD('SECOND', -86400, @seed_now)
);

-- transfer_status_history: 양도 상태 변경 이력
INSERT INTO transfer_status_history (
    history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
) VALUES (
    1, 1, NULL, NULL, 'OPEN', 'LISTING_CREATED', 3, DATEADD('SECOND', -172800, @seed_now)
);
INSERT INTO transfer_status_history (
    history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
) VALUES (
    2, 1, NULL, 'OPEN', 'LOCKED', 'BUYER_RESERVED', 4, DATEADD('SECOND', -86700, @seed_now)
);
INSERT INTO transfer_status_history (
    history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
) VALUES (
    3, NULL, 1, NULL, 'PENDING_PAYMENT', 'ORDER_CREATED', 4, DATEADD('SECOND', -86700, @seed_now)
);
INSERT INTO transfer_status_history (
    history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
) VALUES (
    4, NULL, 1, 'PENDING_PAYMENT', 'PAID', 'PAYMENT_APPROVED', 4, DATEADD('SECOND', -86400, @seed_now)
);
INSERT INTO transfer_status_history (
    history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
) VALUES (
    5, NULL, 1, 'PAID', 'COMPLETED', 'OWNERSHIP_TRANSFERRED', 4, DATEADD('SECOND', -86400, @seed_now)
);
INSERT INTO transfer_status_history (
    history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
) VALUES (
    6, 1, NULL, 'LOCKED', 'CLOSED', 'TRANSFER_COMPLETED', 4, DATEADD('SECOND', -86400, @seed_now)
);
INSERT INTO transfer_status_history (
    history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
) VALUES (
    7, 2, NULL, NULL, 'OPEN', 'LISTING_CREATED', 3, DATEADD('SECOND', -1800, @seed_now)
);
INSERT INTO transfer_status_history (
    history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
) VALUES (
    8, 3, NULL, NULL, 'OPEN', 'LISTING_CREATED', 5, DATEADD('SECOND', -1200, @seed_now)
);
INSERT INTO transfer_status_history (
    history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
) VALUES (
    9, 3, NULL, 'OPEN', 'LOCKED', 'DESIGNATED_INVITATION', 5, DATEADD('SECOND', -1200, @seed_now)
);
INSERT INTO transfer_status_history (
    history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
) VALUES (
    10, NULL, 2, NULL, 'PENDING_ACCEPTANCE', 'DESIGNATED_INVITATION', 5, DATEADD('SECOND', -1200, @seed_now)
);

-- cancellation: 취소 요청
INSERT INTO cancellation (
    cancellation_id, cancellation_no, reservation_id, transfer_order_id, requested_by, reason_code, reason_detail, status, idempotency_key, completed_at, created_at, updated_at
) VALUES (
    1, 'DEV-C-0001', 4, NULL, 6, 'USER_REQUEST', '개발용 전체 취소 사례', 'COMPLETED', 'dev-cancel-1', DATEADD('SECOND', -863940, @seed_now), DATEADD('SECOND', -864000, @seed_now), DATEADD('SECOND', -863940, @seed_now)
);

-- payment: 결제 처리
INSERT INTO payment (
    payment_id, payment_no, reservation_id, transfer_order_id, payer_member_id, payment_method, amount, status, idempotency_key, provider_transaction_id, failure_code, approved_at, created_at, updated_at
) VALUES (
    1, 'DEV-P-0001', 1, NULL, 3, 'CARD', 152000, 'APPROVED', 'dev-payment-1', 'MOCK-P-1', NULL, DATEADD('SECOND', -431880, @seed_now), DATEADD('SECOND', -431940, @seed_now), DATEADD('SECOND', -431880, @seed_now)
);
INSERT INTO payment (
    payment_id, payment_no, reservation_id, transfer_order_id, payer_member_id, payment_method, amount, status, idempotency_key, provider_transaction_id, failure_code, approved_at, created_at, updated_at
) VALUES (
    2, 'DEV-P-0002', 2, NULL, 5, 'CARD', 80000, 'APPROVED', 'dev-payment-2', 'MOCK-P-2', NULL, DATEADD('SECOND', -431280, @seed_now), DATEADD('SECOND', -431340, @seed_now), DATEADD('SECOND', -431280, @seed_now)
);
INSERT INTO payment (
    payment_id, payment_no, reservation_id, transfer_order_id, payer_member_id, payment_method, amount, status, idempotency_key, provider_transaction_id, failure_code, approved_at, created_at, updated_at
) VALUES (
    3, 'DEV-P-0003', 4, NULL, 6, 'CARD', 81000, 'APPROVED', 'dev-payment-3', 'MOCK-P-3', NULL, DATEADD('SECOND', -1295880, @seed_now), DATEADD('SECOND', -1295940, @seed_now), DATEADD('SECOND', -1295880, @seed_now)
);
INSERT INTO payment (
    payment_id, payment_no, reservation_id, transfer_order_id, payer_member_id, payment_method, amount, status, idempotency_key, provider_transaction_id, failure_code, approved_at, created_at, updated_at
) VALUES (
    4, 'DEV-P-0004', 6, NULL, 3, 'CARD', 80000, 'APPROVED', 'dev-payment-4', 'MOCK-P-4', NULL, DATEADD('SECOND', -1727880, @seed_now), DATEADD('SECOND', -1727940, @seed_now), DATEADD('SECOND', -1727880, @seed_now)
);
INSERT INTO payment (
    payment_id, payment_no, reservation_id, transfer_order_id, payer_member_id, payment_method, amount, status, idempotency_key, provider_transaction_id, failure_code, approved_at, created_at, updated_at
) VALUES (
    5, 'DEV-P-0005', NULL, 1, 4, 'CARD', 71000, 'APPROVED', 'dev-payment-5', 'MOCK-P-5', NULL, DATEADD('SECOND', -86400, @seed_now), DATEADD('SECOND', -86460, @seed_now), DATEADD('SECOND', -86400, @seed_now)
);

-- settlement: 양도 거래 정산
INSERT INTO settlement (
    settlement_id, transfer_order_id, net_amount, status, payable_at, hold_reason, paid_at, created_at, updated_at
) VALUES (
    1, 1, 69000, 'HELD', DATEADD('SECOND', 2678400, @seed_now), '개발용 분쟁 검토 대기', NULL, DATEADD('SECOND', -86400, @seed_now), DATEADD('SECOND', -600, @seed_now)
);

-- inquiry: 고객 문의
INSERT INTO inquiry (
    inquiry_id, member_id, category_code, reservation_id, transfer_order_id, title, content, status, created_at, updated_at
) VALUES (
    1, 3, 'BOOKING', 1, NULL, '개별 티켓 양도 문의', '두 장 중 한 장만 양도한 상태를 확인하고 싶습니다.', 'ANSWERED', DATEADD('SECOND', -86100, @seed_now), DATEADD('SECOND', -85800, @seed_now)
);

-- cancellation_item: 취소 대상 상세
INSERT INTO cancellation_item (
    cancellation_item_id, cancellation_id, reservation_item_id, refundable_base_amount, cancel_fee_amount, created_at
) VALUES (
    1, 1, 5, 81000, 0, DATEADD('SECOND', -864000, @seed_now)
);

-- payment_history: 결제 처리 이력
INSERT INTO payment_history (
    event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
) VALUES (
    11, 1, 'REQUESTED', NULL, 'PENDING', 'MOCK_REQUESTED', 'MOCK-E-1-REQUEST', DATEADD('SECOND', -431940, @seed_now)
);
INSERT INTO payment_history (
    event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
) VALUES (
    12, 1, 'APPROVED', 'PENDING', 'APPROVED', 'MOCK_APPROVED', 'MOCK-E-1-APPROVE', DATEADD('SECOND', -431880, @seed_now)
);
INSERT INTO payment_history (
    event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
) VALUES (
    21, 2, 'REQUESTED', NULL, 'PENDING', 'MOCK_REQUESTED', 'MOCK-E-2-REQUEST', DATEADD('SECOND', -431340, @seed_now)
);
INSERT INTO payment_history (
    event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
) VALUES (
    22, 2, 'APPROVED', 'PENDING', 'APPROVED', 'MOCK_APPROVED', 'MOCK-E-2-APPROVE', DATEADD('SECOND', -431280, @seed_now)
);
INSERT INTO payment_history (
    event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
) VALUES (
    31, 3, 'REQUESTED', NULL, 'PENDING', 'MOCK_REQUESTED', 'MOCK-E-3-REQUEST', DATEADD('SECOND', -1295940, @seed_now)
);
INSERT INTO payment_history (
    event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
) VALUES (
    32, 3, 'APPROVED', 'PENDING', 'APPROVED', 'MOCK_APPROVED', 'MOCK-E-3-APPROVE', DATEADD('SECOND', -1295880, @seed_now)
);
INSERT INTO payment_history (
    event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
) VALUES (
    41, 4, 'REQUESTED', NULL, 'PENDING', 'MOCK_REQUESTED', 'MOCK-E-4-REQUEST', DATEADD('SECOND', -1727940, @seed_now)
);
INSERT INTO payment_history (
    event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
) VALUES (
    42, 4, 'APPROVED', 'PENDING', 'APPROVED', 'MOCK_APPROVED', 'MOCK-E-4-APPROVE', DATEADD('SECOND', -1727880, @seed_now)
);
INSERT INTO payment_history (
    event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
) VALUES (
    51, 5, 'REQUESTED', NULL, 'PENDING', 'MOCK_REQUESTED', 'MOCK-E-5-REQUEST', DATEADD('SECOND', -86460, @seed_now)
);
INSERT INTO payment_history (
    event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
) VALUES (
    52, 5, 'APPROVED', 'PENDING', 'APPROVED', 'MOCK_APPROVED', 'MOCK-E-5-APPROVE', DATEADD('SECOND', -86400, @seed_now)
);

-- refund: 환불 처리
INSERT INTO refund (
    refund_id, refund_no, cancellation_id, payment_id, amount, status, idempotency_key, provider_refund_id, failure_code, completed_at, created_at, updated_at
) VALUES (
    1, 'DEV-F-0001', 1, 3, 81000, 'COMPLETED', 'dev-refund-1', 'MOCK-F-1', NULL, DATEADD('SECOND', -863940, @seed_now), DATEADD('SECOND', -864000, @seed_now), DATEADD('SECOND', -863940, @seed_now)
);

-- inquiry_reply: 고객 문의 답변
INSERT INTO inquiry_reply (
    reply_id, inquiry_id, author_id, content, created_at
) VALUES (
    1, 1, 1, '1번 티켓은 양도되었으며 2번 티켓은 원소유자에게 남아 있습니다.', DATEADD('SECOND', -85800, @seed_now)
);

-- dispute: 공식 양도 거래 분쟁
INSERT INTO dispute (
    dispute_id, transfer_order_id, reporter_id, reason_code, content, status, reviewer_id, resolution_detail, cancellation_id, resolved_at, created_at, updated_at
) VALUES (
    1, 1, 4, 'PAYMENT', '개발용 양도 수수료 확인 요청', 'REVIEWING', 1, NULL, NULL, NULL, DATEADD('SECOND', -900, @seed_now), DATEADD('SECOND', -600, @seed_now)
);

