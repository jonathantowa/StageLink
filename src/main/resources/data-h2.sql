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
    1, 1, 1, 1, 'sample-musical', 'StageLink 샘플 뮤지컬', NULL, 120, 15, 96, NULL, '/dev-assets/performance-1.png', '실제 판매와 관계없는 개발용 공연', 'PUBLISHED', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
);
INSERT INTO performance (
    performance_id, organizer_id, category_id, venue_id, slug, title, subtitle, running_minutes, intermission_minutes, min_age_months, cast_description, poster_url, description, status, created_at, updated_at
) VALUES (
    2, 1, 2, 1, 'sample-past-concert', '관람 완료 샘플 콘서트', NULL, 120, 15, 96, NULL, '/dev-assets/performance-2.png', '실제 판매와 관계없는 개발용 공연', 'PUBLISHED', DATEADD('SECOND', -5184000, @seed_now), DATEADD('SECOND', -5184000, @seed_now)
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

