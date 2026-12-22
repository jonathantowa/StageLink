-- SQL Developer F5 | STAGE@FREEPDB1 | UTF-8
SET DEFINE OFF
SET SQLBLANKLINES ON
WHENEVER SQLERROR EXIT FAILURE ROLLBACK
BEGIN
  IF USER <> 'STAGE' OR SYS_CONTEXT('USERENV','CON_NAME') <> 'FREEPDB1' OR SYS_CONTEXT('USERENV','CURRENT_SCHEMA') <> 'STAGE' THEN
    RAISE_APPLICATION_ERROR(-20001,'Connect as STAGE to FREEPDB1.');
  END IF;
END;
/
-- 신규 스키마 전용. 현재 UTC 시각을 한 번만 읽고 한국 날짜를 기준으로 회차를 생성한다.
-- 원본의 고정 전시일과 테스트용 해시, 경로, 식별자는 유지한다.
DECLARE
  v_seed_now CONSTANT TIMESTAMP(6) := SYS_EXTRACT_UTC(SYSTIMESTAMP);
  v_schedule_date CONSTANT TIMESTAMP(6) := TRUNC(v_seed_now + INTERVAL '9' HOUR);
  v_bought CONSTANT TIMESTAMP(6) := v_seed_now - INTERVAL '2' DAY;
  v_exhibit_bought CONSTANT TIMESTAMP(6) := TIMESTAMP '2026-12-18 01:00:00';
  v_rows NUMBER;
BEGIN
  SELECT COUNT(*) INTO v_rows FROM member;
  IF v_rows > 0 THEN
    RAISE_APPLICATION_ERROR(-20003, 'Seed requires empty tables.');
  END IF;

  INSERT INTO member (
      member_id, login_id, password_hash, member_name, email, phone, role, status, withdrawn_at, created_at, updated_at
  ) VALUES (
      1, 'admin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '운영자', 'admin@example.test', '01000000001', 'ADMIN', 'ACTIVE', NULL, (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO member (
      member_id, login_id, password_hash, member_name, email, phone, role, status, withdrawn_at, created_at, updated_at
  ) VALUES (
      2, 'organizer', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '주최자', 'organizer@example.test', '01000000002', 'ORGANIZER', 'ACTIVE', NULL, (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO member (
      member_id, login_id, password_hash, member_name, email, phone, role, status, withdrawn_at, created_at, updated_at
  ) VALUES (
      3, 'alice', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '김예매', 'alice@example.test', '01000000003', 'USER', 'ACTIVE', NULL, (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO member (
      member_id, login_id, password_hash, member_name, email, phone, role, status, withdrawn_at, created_at, updated_at
  ) VALUES (
      4, 'bob', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '이양수', 'bob@example.test', '01000000004', 'USER', 'ACTIVE', NULL, (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO member (
      member_id, login_id, password_hash, member_name, email, phone, role, status, withdrawn_at, created_at, updated_at
  ) VALUES (
      5, 'carol', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '박지정', 'carol@example.test', '01000000005', 'USER', 'ACTIVE', NULL, (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO member (
      member_id, login_id, password_hash, member_name, email, phone, role, status, withdrawn_at, created_at, updated_at
  ) VALUES (
      6, 'restricted', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '최제한', 'restricted@example.test', '01000000006', 'USER', 'ACTIVE', NULL, (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );

  INSERT INTO category (
      category_id, category_code, category_name, sort_order, status, created_at, updated_at
  ) VALUES (
      1, 'MUSICAL', '뮤지컬', 1, 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO category (
      category_id, category_code, category_name, sort_order, status, created_at, updated_at
  ) VALUES (
      2, 'CONCERT', '콘서트', 2, 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO category (
      category_id, category_code, category_name, sort_order, status, created_at, updated_at
  ) VALUES (
      3, 'PLAY', '연극', 3, 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO category (
      category_id, category_code, category_name, sort_order, status, created_at, updated_at
  ) VALUES (
      4, 'CLASSIC', '클래식·무용', 4, 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO category (
      category_id, category_code, category_name, sort_order, status, created_at, updated_at
  ) VALUES (
      5, 'FAMILY', '아동·가족', 5, 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );

  INSERT INTO venue (
      venue_id, venue_name, region_code, address, contact_phone, description, status, created_at, updated_at
  ) VALUES (
      1, 'StageLink 테스트 공연장', 'SEOUL', '서울특별시 테스트로 1', '0200000001', '개발용 가상 지정석 공연장', 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );

  INSERT INTO banner (
      banner_id, title, image_path, link_path, sort_order, starts_at, ends_at, status, created_at, updated_at
  ) VALUES (
      1, '사이먼 도미닉 〈SIMON SAYS〉', '/react/images/performance/banner/concert.png', '/performances/1200', 1, (v_seed_now + NUMTODSINTERVAL(-864000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(1728000, 'SECOND')), 'PUBLISHED', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO banner (
      banner_id, title, image_path, link_path, sort_order, starts_at, ends_at, status, created_at, updated_at
  ) VALUES (    2, '풍월주', '/react/images/performance/banner/musical.png', '/performances/1100', 2, (v_seed_now + NUMTODSINTERVAL(-864000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(1728000, 'SECOND')), 'PUBLISHED', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO banner (
      banner_id, title, image_path, link_path, sort_order, starts_at, ends_at, status, created_at, updated_at
  ) VALUES (    3, '헌토피아 헌트 슬로넴', '/react/images/performance/banner/exhibition.png', '/performances/1600', 3, (v_seed_now + NUMTODSINTERVAL(-864000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(1728000, 'SECOND')), 'PUBLISHED', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO banner (
      banner_id, title, image_path, link_path, sort_order, starts_at, ends_at, status, created_at, updated_at
  ) VALUES (    4, '반짝이는 숲의 우체국', '/react/images/performance/banner/forest.svg', '/performances/6', 4, (v_seed_now + NUMTODSINTERVAL(-864000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(1728000, 'SECOND')), 'ARCHIVED', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );

  INSERT INTO faq (
      faq_id, category_code, question, answer, sort_order, status, created_at, updated_at
  ) VALUES (
      1, 'BOOKING', '좌석 선점은 언제 만료되나요?', '서버가 반환하는 선점 만료 시각을 확인해 주세요.', 1, 'PUBLISHED', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO faq (
      faq_id, category_code, question, answer, sort_order, status, created_at, updated_at
  ) VALUES (
      2, 'TRANSFER', '양도 후 이전 코드를 사용할 수 있나요?', '이전 코드는 폐기되며 현재 소유자의 새 코드만 유효합니다.', 2, 'PUBLISHED', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );

  INSERT INTO member_restriction (
      restriction_id, member_id, restricted_by, restriction_type, reason, starts_at, ends_at, released_by, released_at, release_reason, created_at, updated_at
  ) VALUES (
      1, 6, 1, 'ALL', '개발용 이용 제한 사례', (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(604800, 'SECOND')), NULL, NULL, NULL, (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND'))
  );

  INSERT INTO member (member_id, login_id, password_hash, member_name, email, phone, role, status, created_at, updated_at)
  SELECT 100+x, 'organizer'||x, m.password_hash, '주최자'||x, 'organizer'||x||'@example.test',
         '010000001'||LPAD(CAST(x AS VARCHAR2(40)),2,'0'), 'ORGANIZER', 'ACTIVE', m.created_at, m.updated_at
  FROM member m CROSS JOIN (SELECT LEVEL + (1) AS x FROM dual CONNECT BY LEVEL <= 9) WHERE m.member_id=2;

  INSERT INTO organizer (organizer_id, member_id, business_number, organizer_name, contact_phone, contact_email, status, created_at, updated_at)
  SELECT o.n, m.member_id, CAST(1234567890+o.n AS VARCHAR2(40)), o.company, m.phone, m.email, 'ACTIVE', m.created_at, m.updated_at
  FROM (
      SELECT 2 AS n, '브로드웨이컴퍼니' AS company FROM dual
      UNION ALL
      SELECT 3, '뮤즈프로덕션' FROM dual
      UNION ALL
      SELECT 4, '사운드웨이브' FROM dual
      UNION ALL
      SELECT 5, '라이브팩토리' FROM dual
      UNION ALL
      SELECT 6, '아트브릿지' FROM dual
      UNION ALL
      SELECT 7, '클래식아트' FROM dual
      UNION ALL
      SELECT 8, '키즈드림컴퍼니' FROM dual
      UNION ALL
      SELECT 9, '컬처스페이스' FROM dual
      UNION ALL
      SELECT 10, '페스타코리아' FROM dual
  ) o
  JOIN member m ON m.member_id=100+o.n;

  INSERT INTO organizer (
      organizer_id, member_id, business_number, organizer_name, contact_phone, contact_email, status, created_at, updated_at
  ) VALUES (
      1, 2, '1234567890', '스테이지링크 테스트 주최사', '0200000000', 'organizer@example.test', 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );

  INSERT INTO seat (
      seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
  ) VALUES (
      1, 1, '1', 'A', 'A', '1', 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO seat (
      seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
  ) VALUES (
      2, 1, '1', 'A', 'A', '2', 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO seat (
      seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
  ) VALUES (
      3, 1, '1', 'A', 'A', '3', 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO seat (
      seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
  ) VALUES (
      4, 1, '1', 'A', 'A', '4', 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO seat (
      seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
  ) VALUES (
      5, 1, '1', 'A', 'A', '5', 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO seat (
      seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
  ) VALUES (
      6, 1, '1', 'A', 'A', '6', 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO seat (
      seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
  ) VALUES (
      7, 1, '1', 'A', 'A', '7', 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO seat (
      seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
  ) VALUES (
      8, 1, '1', 'A', 'A', '8', 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO seat (
      seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
  ) VALUES (
      9, 1, '1', 'A', 'A', '9', 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO seat (
      seat_id, venue_id, floor_label, section_name, row_label, seat_number, status, created_at, updated_at
  ) VALUES (
      10, 1, '1', 'A', 'A', '10', 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );

  INSERT INTO notification (
      notification_id, member_id, notification_type, title, content, read_at, created_at
  ) VALUES (
      1, 4, 'TRANSFER', '양도 완료', '새 소유자로 티켓이 이전되었습니다.', NULL, (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND'))
  );
  INSERT INTO notification (
      notification_id, member_id, notification_type, title, content, read_at, created_at
  ) VALUES (
      2, 6, 'REFUND', '모의 환불 완료', '개발용 모의 환불이 완료되었습니다.', NULL, (v_seed_now + NUMTODSINTERVAL(-863940, 'SECOND'))
  );
  INSERT INTO notification (
      notification_id, member_id, notification_type, title, content, read_at, created_at
  ) VALUES (
      3, 3, 'TRANSFER', '지정 양도 초대', '수락 대기 중인 지정 양도가 있습니다.', NULL, (v_seed_now + NUMTODSINTERVAL(-1200, 'SECOND'))
  );
  INSERT INTO notification (
      notification_id, member_id, notification_type, title, content, read_at, created_at
  ) VALUES (
      4, 3, 'SETTLEMENT', '정산 검토 안내', '정산 계좌 확인로 정산이 보류되었습니다.', NULL, (v_seed_now + NUMTODSINTERVAL(-600, 'SECOND'))
  );

  INSERT INTO performance (
      performance_id, organizer_id, category_id, venue_id, slug, title, subtitle, running_minutes, intermission_minutes, min_age_months, cast_description, poster_path, description, status, created_at, updated_at
  ) VALUES (
      1, 1, 1, 1, 'sample-musical', 'StageLink 샘플 뮤지컬', NULL, 120, 15, 96, NULL, '/react/images/performance/poster/musical/sample-musical.svg', '실제 판매와 관계없는 개발용 공연', 'PUBLISHED', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO performance (
      performance_id, organizer_id, category_id, venue_id, slug, title, subtitle, running_minutes, intermission_minutes, min_age_months, cast_description, poster_path, description, status, created_at, updated_at
  ) VALUES (
      2, 1, 2, 1, 'sample-past-concert', '관람 완료 샘플 콘서트', NULL, 120, 15, 96, NULL, '/react/images/performance/poster/concert/sample-past-concert.svg', '실제 판매와 관계없는 개발용 공연', 'PUBLISHED', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );

  INSERT INTO performance_session (
      session_id, performance_id, starts_at, ends_at, booking_opens_at, booking_closes_at, cancel_closes_at, max_tickets_per_member, status, created_at, updated_at
  ) VALUES (
      1, 1, (v_seed_now + NUMTODSINTERVAL(2592000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(2599200, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-3456000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(2505600, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(2505600, 'SECOND')), 2, 'OPEN', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO performance_session (
      session_id, performance_id, starts_at, ends_at, booking_opens_at, booking_closes_at, cancel_closes_at, max_tickets_per_member, status, created_at, updated_at
  ) VALUES (
      2, 2, (v_seed_now + NUMTODSINTERVAL(-864000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-856800, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-3456000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-950400, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-950400, 'SECOND')), 2, 'COMPLETED', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );

  INSERT INTO category (category_id, category_code, category_name, sort_order) VALUES (6, 'EXHIBITION', '전시', 6);
  INSERT INTO category (category_id, category_code, category_name, sort_order) VALUES (7, 'FESTIVAL', '축제·레저', 7);

  INSERT INTO venue (venue_id, venue_name, region_code, address, description) VALUES (2, '스테이지링크 아트홀', 'SEOUL', '서울 마포구 무대길 12', '뮤지컬 전용 대극장');
  INSERT INTO venue (venue_id, venue_name, region_code, address, description) VALUES (3, '한강 콘서트홀', 'SEOUL', '서울 영등포구 선율로 28', '강변 산책로와 연결된 콘서트홀');
  INSERT INTO venue (venue_id, venue_name, region_code, address, description) VALUES (4, '바다정원 야외무대', 'BUSAN', '부산 수영구 바다정원길 3', '해변 잔디광장 야외무대');
  INSERT INTO venue (venue_id, venue_name, region_code, address, description) VALUES (5, '별빛 어린이극장', 'GYEONGGI', '경기 성남시 별빛숲길 7', '어린이 방석과 유모차 보관소 운영');
  INSERT INTO venue (venue_id, venue_name, region_code, address, description) VALUES (6, '대학로 작은무대', 'SEOUL', '서울 종로구 극장길 16', '객석과 무대가 가까운 소극장');
  INSERT INTO venue (venue_id, venue_name, region_code, address, description) VALUES (7, '개항장 갤러리', 'INCHEON', '인천 중구 그림길 21', '옛 창고를 개조한 기획 전시관');
  INSERT INTO venue (venue_id, venue_name, region_code, address, description) VALUES (8, '가온 아트센터', 'DAEJEON', '대전 유성구 가온길 35', '복합문화센터 2층 대공연장');
  INSERT INTO venue (venue_id, venue_name, region_code, address, description) VALUES (9, '달빛 미술관', 'DAEGU', '대구 중구 달빛로 18', '미디어 아트 전용 전시관');
  INSERT INTO venue (venue_id, venue_name, region_code, address, description) VALUES (10, '서울 서화관', 'SEOUL', '서울 중구 서화길 6', '별관 1층 기획전시실');

  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (3, 1, 1, 2, 'midnight', '미드나잇 인 서울', 'A MUSICAL LETTER TO THE NIGHT', 140, 20, 96, '서하진, 윤도현우', '막차가 떠난 서울역에서 두 작곡가가 미완성 악보의 주인을 찾아 나선다.', 'PUBLISHED', '/react/images/performance/poster/musical/midnight.png');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (4, 1, 4, 3, 'winter', '윈터 심포니', 'AN EVENING WITH THE ORCHESTRA', 110, 15, 96, '한강 필하모닉', '현악 서곡부터 대편성 교향곡까지 겨울의 하루를 연주한다.', 'PUBLISHED', '/react/images/performance/poster/classic/winter.svg');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (5, 1, 7, 4, 'picnic', '가든 뮤직 페스티벌', 'SLOW DAYS, GOOD MUSIC', 420, 0, 0, '밴드 모래, 오후세시', '바닷가 잔디밭에서 어쿠스틱과 밴드 라이브를 즐기는 피크닉 공연.', 'PUBLISHED', '/react/images/performance/poster/festival/picnic.svg');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (6, 1, 5, 5, 'forest', '반짝이는 숲의 우체국', 'A LITTLE ADVENTURE FOR EVERYONE', 60, 0, 36, '극단 나뭇잎', '길을 잃은 편지를 배달하는 다람쥐와 함께하는 참여형 인형극.', 'PUBLISHED', '/react/images/performance/poster/family/forest.svg');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (7, 1, 3, 6, 'letter', '너에게 남긴 편지', 'A SMALL STORY, A LONG MEMORY', 90, 0, 168, '정이안, 김소윤', '문을 닫는 헌책방에서 십 년 전의 편지를 발견한 두 사람의 이야기.', 'PUBLISHED', '/react/images/performance/poster/play/letter.svg');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (8, 1, 6, 10, 'chusa', '추사 김정희와 그의 동반자', 'THE ART OF A LIFETIME', 70, 0, 0, NULL, '편지와 서화를 따라 추사와 벗들의 교류를 살펴보는 기획전.', 'PUBLISHED', '/react/images/performance/poster/exhibition/chusa.svg');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (9, 1, 6, 9, 'dunhuang', '천년의 봉인을 열다', 'DUNHUANG · A THOUSAND YEARS', 60, 0, 0, NULL, '실크로드의 벽화를 빛과 소리로 재구성한 미디어 전시.', 'PUBLISHED', '/react/images/performance/poster/exhibition/dunhuang.svg');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (10, 1, 2, 8, 'echo', '잔향 전국투어 대전', 'ECHO LIVE TOUR', 120, 0, 96, '밴드 잔향', '두 번째 앨범 전곡을 라이브로 선보이는 전국투어 대전 공연.', 'PUBLISHED', '/react/images/performance/poster/concert/echo.svg');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (11, 1, 6, 7, 'port', '항구의 시간', 'PORT IN FOCUS', 50, 0, 0, NULL, '서로 다른 세대의 사진가들이 기록한 항구의 아침.', 'PUBLISHED', '/react/images/performance/poster/exhibition/port.svg');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (12, 1, 4, 8, 'ballet', '달의 정원', 'MOONLIGHT BALLET', 100, 15, 84, '가온 발레단', '달의 움직임을 일곱 장면으로 그려 낸 창작 발레.', 'PUBLISHED', '/react/images/performance/poster/classic/ballet.svg');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (13, 1, 1, 2, 'radio', '라디오 상점', 'ON AIR', 125, 15, 96, '유하람, 최은서', '사연을 수리하는 라디오 상점에서 벌어지는 레트로 뮤지컬.', 'PUBLISHED', '/react/images/performance/poster/musical/radio.svg');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (14, 1, 3, 6, 'platform', '플랫폼 7번', 'LAST TRAIN', 95, 0, 156, '극단 일곱', '마지막 열차를 기다리는 승객들의 엇갈린 증언을 좇는 추리극.', 'PUBLISHED', '/react/images/performance/poster/play/platform.svg');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (15, 1, 6, 9, 'prism', '색의 파장', 'PRISM', 55, 0, 0, NULL, '관람객의 발걸음에 반응하는 빛의 설치 작품 열두 점.', 'PUBLISHED', '/react/images/performance/poster/exhibition/prism.svg');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (16, 1, 5, 5, 'whale', '고래와 작은 별', 'LITTLE STAR', 55, 0, 24, '별빛 그림자극단', '밤하늘을 헤엄치는 고래를 따라가는 그림자 음악극.', 'PUBLISHED', '/react/images/performance/poster/family/whale.svg');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (17, 1, 2, 3, 'blue', '블루아워 재즈 나이트', 'BLUE HOUR', 100, 0, 96, '블루아워 퀸텟', '피아노와 색소폰으로 다시 듣는 영화 속 재즈.', 'PUBLISHED', '/react/images/performance/poster/concert/blue.svg');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (18, 1, 6, 7, 'paper', '종이로 지은 도시', 'PAPER CITY', 75, 0, 0, NULL, '종이 건축 모형으로 재현한 골목과 광장을 걷는 체험전.', 'PUBLISHED', '/react/images/performance/poster/exhibition/paper.svg');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (19, 1, 7, 4, 'wave', '파도 위의 재즈', 'WAVE FEST', 240, 0, 0, '파도 브라스 외 3팀', '해 질 무렵 시작하는 야외 재즈 릴레이.', 'PUBLISHED', '/react/images/performance/poster/festival/wave.svg');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, cast_description, description, status, poster_path) VALUES (20, 1, 2, 8, 'orbit', '궤도 단독 콘서트', 'ORBIT LIVE', 115, 0, 96, '궤도', '신곡과 어쿠스틱 편곡을 함께 선보이는 소극장 라이브.', 'PUBLISHED', '/react/images/performance/poster/concert/orbit.svg');

  INSERT INTO venue (venue_id, venue_name, region_code, description)
  SELECT 100 + g.genre_no * 10 + r.region_no, r.city || ' ' || g.hall, r.region_code, '지역 투어 시연용 가상 공연장'
  FROM (
      SELECT 1 AS genre_no, '드림시어터' AS hall FROM dual
      UNION ALL
      SELECT 2, '뮤직아레나' FROM dual
      UNION ALL
      SELECT 3, '예술극장' FROM dual
      UNION ALL
      SELECT 4, '심포니홀' FROM dual
      UNION ALL
      SELECT 5, '어린이문화관' FROM dual
      UNION ALL
      SELECT 6, '아트스페이스' FROM dual
  ) g
  CROSS JOIN (
      SELECT 0 AS region_no, '서울' AS city, 'SEOUL' AS region_code FROM dual
      UNION ALL
      SELECT 1, '부산', 'BUSAN' FROM dual
      UNION ALL
      SELECT 2, '대구', 'DAEGU' FROM dual
      UNION ALL
      SELECT 3, '인천', 'INCHEON' FROM dual
      UNION ALL
      SELECT 4, '대전', 'DAEJEON' FROM dual
      UNION ALL
      SELECT 5, '광주', 'GWANGJU' FROM dual
      UNION ALL
      SELECT 6, '경기', 'GYEONGGI' FROM dual
      UNION ALL
      SELECT 7, '제주', 'JEJU' FROM dual
  ) r;

  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (170, '강남아이즈 미디어 윈터페스타 행사장', 'SEOUL', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (171, '울산 성남동 눈꽃축제 행사장', 'ULSAN', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (172, '대천겨울바다사랑축제 행사장', 'CHUNGNAM', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (173, '한강페스티벌 행사장', 'SEOUL', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (174, '청계천의 빛 행사장', 'SEOUL', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (175, '서울라이트 DDP 겨울 행사장', 'SEOUL', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (176, '함평 겨울빛축제 행사장', 'JEONNAM', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (177, '운정호수공원 불꽃축제 행사장', 'GYEONGGI', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (178, '정미년 해맞이 행사 with 주문진 도깨비 불꽃 축제 행사장', 'GANGWON', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (179, '전주제야축제 행사장', 'JEONBUK', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (180, '서천 마량진항 해넘이 해돋이 행사장', 'CHUNGNAM', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (181, '카운트다운 부산 행사장', 'BUSAN', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (182, '수성빛예술제 행사장', 'DAEGU', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (183, '서울라이트 광화문 행사장', 'SEOUL', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (184, '해운대 빛축제 행사장', 'BUSAN', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (185, '광복로 겨울빛 트리축제 행사장', 'BUSAN', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (186, '서울빛초롱축제 행사장', 'SEOUL', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (187, '얼음나라화천 산천어축제 행사장', 'GANGWON', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (188, '평창송어축제 행사장', 'GANGWON', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (189, '포천백운계곡 동장군축제 행사장', 'GYEONGGI', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (190, '온천천 빛축제 행사장', 'BUSAN', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (191, '철원 한탄강 얼음트레킹 축제 행사장', 'GANGWON', '시연용 행사장');
  INSERT INTO venue (venue_id, venue_name, region_code, description) VALUES (192, '양평빙송어축제 행사장', 'GYEONGGI', '시연용 행사장');

  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title, subtitle,
      running_minutes, intermission_minutes, min_age_months, poster_path, description, status)
  SELECT p.pid,

         CASE p.genre_no
             WHEN 1 THEN CASE WHEN p.work_no=1 THEN 1 ELSE 2+MOD(p.work_no,2) END
             WHEN 2 THEN 4+MOD(p.work_no,2)
             WHEN 3 THEN CASE WHEN p.work_no=0 THEN 1 WHEN MOD(p.work_no,3)=0 THEN 3 ELSE 6 END
             WHEN 4 THEN 7
             WHEN 5 THEN 8
             WHEN 6 THEN CASE WHEN p.work_no=0 THEN 2 ELSE 9 END
             WHEN 7 THEN CASE WHEN MOD(p.work_no,3)=0 THEN 5 ELSE 10 END
         END, p.genre_no, v.venue_id, 'dec-' || p.pid,
         p.work_title || ' · ' || CASE WHEN p.genre_no = 7 THEN CASE WHEN p.seq < 23 THEN '1차' ELSE '2차' END
                                     ELSE SUBSTR(v.venue_name, 1, 2) END,
         'StageLink · ' || p.work_title, p.minutes_total, CASE WHEN p.minutes_total >= 110 THEN 15 ELSE 0 END,
         p.age_months, p.poster, '시연용 일정입니다. 실제 행사 장소와 기간, 관람 조건은 주최사 공지를 확인해 주세요.', 'PUBLISHED'
  FROM (
      SELECT 1000 + a.genre_no * 100 + a.seq AS pid, a.*,
             CASE WHEN a.genre_no = 7 THEN 170 + a.work_no
                  ELSE 100 + a.genre_no * 10 + MOD(a.seq + 3 * FLOOR(a.seq / 16.0), 8) END AS hall_id
      FROM (
          SELECT w.*, c.minutes_total, c.age_months, c.extra_count, w.work_no + t.leg * c.work_count AS seq
          FROM (
      SELECT 1 AS genre_no, 0 AS work_no, '풍월주' AS work_title, '/react/images/performance/poster/musical/001.jpg' AS poster FROM dual
      UNION ALL
      SELECT 1, 1, '앨런튜링', '/react/images/performance/poster/musical/002.jpg' FROM dual
      UNION ALL
      SELECT 1, 2, '얼음나무 숲', '/react/images/performance/poster/musical/003.jpg' FROM dual
      UNION ALL
      SELECT 1, 3, '로미오와 줄리엣', '/react/images/performance/poster/musical/004.jpg' FROM dual
      UNION ALL
      SELECT 1, 4, '렛미플라이', '/react/images/performance/poster/musical/005.jpg' FROM dual
      UNION ALL
      SELECT 1, 5, '두 도시 이야기', '/react/images/performance/poster/musical/006.jpg' FROM dual
      UNION ALL
      SELECT 1, 6, '인간실격 사양 편', '/react/images/performance/poster/musical/007.jpg' FROM dual
      UNION ALL
      SELECT 1, 7, '샤이닝', '/react/images/performance/poster/musical/008.jpg' FROM dual
      UNION ALL
      SELECT 1, 8, '윌리엄과 윌리엄의 윌리엄들', '/react/images/performance/poster/musical/009.jpg' FROM dual
      UNION ALL
      SELECT 1, 9, '이상한 변호사 우영우', '/react/images/performance/poster/musical/010.jpg' FROM dual
      UNION ALL
      SELECT 1, 10, '마하고니', '/react/images/performance/poster/musical/011.jpg' FROM dual
      UNION ALL
      SELECT 1, 11, '드리머스', '/react/images/performance/poster/musical/012.jpg' FROM dual
      UNION ALL
      SELECT 1, 12, '비도크', '/react/images/performance/poster/musical/013.jpg' FROM dual
      UNION ALL
      SELECT 1, 13, '바람으로의 여행', '/react/images/performance/poster/musical/014.jpg' FROM dual
      UNION ALL
      SELECT 1, 14, '써니텐', '/react/images/performance/poster/musical/015.jpg' FROM dual
      UNION ALL
      SELECT 1, 15, '크리스마스 캐럴', '/react/images/performance/poster/musical/016.jpg' FROM dual
      UNION ALL
      SELECT 2, 0, '사이먼 도미닉 〈SIMON SAYS〉', '/react/images/performance/poster/concert/001.jpg' FROM dual
      UNION ALL
      SELECT 2, 1, 'Cho Q May 〈Starlight Map〉', '/react/images/performance/poster/concert/002.jpg' FROM dual
      UNION ALL
      SELECT 2, 2, '하동균 〈AFTERGLOW〉', '/react/images/performance/poster/concert/003.png' FROM dual
      UNION ALL
      SELECT 2, 3, '마이 보이즈 콘서트', '/react/images/performance/poster/concert/004.jpg' FROM dual
      UNION ALL
      SELECT 2, 4, '새울 〈Steal The Dawn〉', '/react/images/performance/poster/concert/005.jpg' FROM dual
      UNION ALL
      SELECT 2, 5, '장한음 팬콘서트', '/react/images/performance/poster/concert/006.jpg' FROM dual
      UNION ALL
      SELECT 2, 6, '미나미 〈Timesick Traveler〉', '/react/images/performance/poster/concert/007.jpg' FROM dual
      UNION ALL
      SELECT 2, 7, '김나영 〈Na〉', '/react/images/performance/poster/concert/008.jpg' FROM dual
      UNION ALL
      SELECT 2, 8, '임한별 〈크리스마스타〉', '/react/images/performance/poster/concert/009.jpg' FROM dual
      UNION ALL
      SELECT 2, 9, '카와사키 타카야 라이브', '/react/images/performance/poster/concert/010.jpg' FROM dual
      UNION ALL
      SELECT 2, 10, 'TIOT 팬미팅', '/react/images/performance/poster/concert/011.jpg' FROM dual
      UNION ALL
      SELECT 2, 11, '나상현씨밴드 〈Yearbook〉', '/react/images/performance/poster/concert/012.jpg' FROM dual
      UNION ALL
      SELECT 2, 12, '너드커넥션', '/react/images/performance/poster/concert/013.jpg' FROM dual
      UNION ALL
      SELECT 2, 13, '체리필터 연말 콘서트', '/react/images/performance/poster/concert/014.jpg' FROM dual
      UNION ALL
      SELECT 2, 14, '정준일 × 신인류', '/react/images/performance/poster/concert/015.jpg' FROM dual
      UNION ALL
      SELECT 2, 15, '서인국 〈TWO SIDES〉', '/react/images/performance/poster/concert/016.jpg' FROM dual
      UNION ALL
      SELECT 3, 0, '음악극 설강화', '/react/images/performance/poster/play/001.jpg' FROM dual
      UNION ALL
      SELECT 3, 1, '두 번째 아이', '/react/images/performance/poster/play/002.jpg' FROM dual
      UNION ALL
      SELECT 3, 2, '슛 더 크로우', '/react/images/performance/poster/play/003.jpg' FROM dual
      UNION ALL
      SELECT 3, 3, '포쉬', '/react/images/performance/poster/play/004.jpg' FROM dual
      UNION ALL
      SELECT 3, 4, '바닷마을 다이어리', '/react/images/performance/poster/play/005.jpg' FROM dual
      UNION ALL
      SELECT 3, 5, '안녕, 피터팬', '/react/images/performance/poster/play/006.jpg' FROM dual
      UNION ALL
      SELECT 3, 6, '인트라 무로스', '/react/images/performance/poster/play/007.jpg' FROM dual
      UNION ALL
      SELECT 3, 7, '꽃의 비밀', '/react/images/performance/poster/play/008.jpg' FROM dual
      UNION ALL
      SELECT 3, 8, '오픈 더 도어', '/react/images/performance/poster/play/009.jpg' FROM dual
      UNION ALL
      SELECT 3, 9, '돌고돌아, 도라희', '/react/images/performance/poster/play/010.jpg' FROM dual
      UNION ALL
      SELECT 3, 10, 'NEW 오! 나의 귀신님', '/react/images/performance/poster/play/011.jpg' FROM dual
      UNION ALL
      SELECT 3, 11, '701호', '/react/images/performance/poster/play/012.jpg' FROM dual
      UNION ALL
      SELECT 3, 12, '오마이갓', '/react/images/performance/poster/play/013.jpg' FROM dual
      UNION ALL
      SELECT 3, 13, '비누향기', '/react/images/performance/poster/play/014.jpg' FROM dual
      UNION ALL
      SELECT 3, 14, '연모', '/react/images/performance/poster/play/015.jpg' FROM dual
      UNION ALL
      SELECT 3, 15, '조각', '/react/images/performance/poster/play/016.jpg' FROM dual
      UNION ALL
      SELECT 4, 0, '강남합창단 〈Winter Wonderland〉', '/react/images/performance/poster/classic/001.jpg' FROM dual
      UNION ALL
      SELECT 4, 1, '앙상블 쉼표 정기연주회', '/react/images/performance/poster/classic/002.jpg' FROM dual
      UNION ALL
      SELECT 4, 2, '필하모닉스 내한공연', '/react/images/performance/poster/classic/003.jpg' FROM dual
      UNION ALL
      SELECT 4, 3, '박혜현의 모차르트 소나타', '/react/images/performance/poster/classic/004.jpg' FROM dual
      UNION ALL
      SELECT 4, 4, 'KBS교향악단 〈합창〉', '/react/images/performance/poster/classic/005.jpg' FROM dual
      UNION ALL
      SELECT 4, 5, '발레 호두까기인형', '/react/images/performance/poster/classic/006.jpg' FROM dual
      UNION ALL
      SELECT 4, 6, '조수미와 빈 요한 슈트라우스 오케스트라', '/react/images/performance/poster/classic/007.jpg' FROM dual
      UNION ALL
      SELECT 4, 7, '손세혁 피아노 독주회', '/react/images/performance/poster/classic/008.jpg' FROM dual
      UNION ALL
      SELECT 4, 8, '바로크 in 모던', '/react/images/performance/poster/classic/009.jpg' FROM dual
      UNION ALL
      SELECT 4, 9, '장희재 비올라 독주회', '/react/images/performance/poster/classic/010.jpg' FROM dual
      UNION ALL
      SELECT 4, 10, '김선욱 베토벤 소나타', '/react/images/performance/poster/classic/011.jpg' FROM dual
      UNION ALL
      SELECT 4, 11, '김규연 〈환상 속 원형〉', '/react/images/performance/poster/classic/012.jpg' FROM dual
      UNION ALL
      SELECT 4, 12, '차이코프스키와 라흐마니노프', '/react/images/performance/poster/classic/013.jpg' FROM dual
      UNION ALL
      SELECT 4, 13, '박정로 피아노 독주회', '/react/images/performance/poster/classic/014.jpg' FROM dual
      UNION ALL
      SELECT 4, 14, '라 플루티시모 크리스마스 이야기', '/react/images/performance/poster/classic/015.jpg' FROM dual
      UNION ALL
      SELECT 4, 15, '소프라노 이정민 독창회', '/react/images/performance/poster/classic/016.jpg' FROM dual
      UNION ALL
      SELECT 5, 0, '인싸가족', '/react/images/performance/poster/family/001.jpg' FROM dual
      UNION ALL
      SELECT 5, 1, '성냥팔이소녀', '/react/images/performance/poster/family/002.jpg' FROM dual
      UNION ALL
      SELECT 5, 2, '오즈의 마법사', '/react/images/performance/poster/family/003.jpg' FROM dual
      UNION ALL
      SELECT 5, 3, '리얼공룡쇼 다이노', '/react/images/performance/poster/family/004.jpg' FROM dual
      UNION ALL
      SELECT 5, 4, '산타클로스', '/react/images/performance/poster/family/005.jpg' FROM dual
      UNION ALL
      SELECT 5, 5, '어린이 마술쇼', '/react/images/performance/poster/family/006.jpg' FROM dual
      UNION ALL
      SELECT 5, 6, '돼지책', '/react/images/performance/poster/family/007.jpg' FROM dual
      UNION ALL
      SELECT 5, 7, '슈퍼윙스', '/react/images/performance/poster/family/008.jpg' FROM dual
      UNION ALL
      SELECT 5, 8, '버블J의 스노우쇼', '/react/images/performance/poster/family/009.jpg' FROM dual
      UNION ALL
      SELECT 5, 9, '빨간모자', '/react/images/performance/poster/family/010.jpg' FROM dual
      UNION ALL
      SELECT 5, 10, '산타와 루돌프', '/react/images/performance/poster/family/011.jpg' FROM dual
      UNION ALL
      SELECT 5, 11, '사랑의 하츄핑 고래보석의 전설', '/react/images/performance/poster/family/012.jpg' FROM dual
      UNION ALL
      SELECT 5, 12, '콧구멍을 후비면', '/react/images/performance/poster/family/013.jpg' FROM dual
      UNION ALL
      SELECT 5, 13, '스크루지의 크리스마스 캐롤', '/react/images/performance/poster/family/014.jpg' FROM dual
      UNION ALL
      SELECT 5, 14, '사라진 모래상자', '/react/images/performance/poster/family/015.jpg' FROM dual
      UNION ALL
      SELECT 5, 15, '라푼젤', '/react/images/performance/poster/family/016.jpg' FROM dual
      UNION ALL
      SELECT 6, 0, '헌토피아 헌트 슬로넴', '/react/images/performance/poster/exhibition/001.jpg' FROM dual
      UNION ALL
      SELECT 6, 1, '봉주르, 장자크 상페', '/react/images/performance/poster/exhibition/002.jpg' FROM dual
      UNION ALL
      SELECT 6, 2, '장-미셸 오토니엘 〈사랑 안의 미로〉', '/react/images/performance/poster/exhibition/003.jpg' FROM dual
      UNION ALL
      SELECT 6, 3, '진격의 거인展 FINAL', '/react/images/performance/poster/exhibition/004.jpg' FROM dual
      UNION ALL
      SELECT 6, 4, '김용빈 사진전 Belle Epoque', '/react/images/performance/poster/exhibition/005.jpg' FROM dual
      UNION ALL
      SELECT 6, 5, '꽃을 사랑한 화가 미셸 앙리', '/react/images/performance/poster/exhibition/006.jpg' FROM dual
      UNION ALL
      SELECT 6, 6, '만 레이와 외젠 앗제 사진전', '/react/images/performance/poster/exhibition/007.jpg' FROM dual
      UNION ALL
      SELECT 6, 7, '조선시대 성시도, 다시 깨어나다', '/react/images/performance/poster/exhibition/008.jpg' FROM dual
      UNION ALL
      SELECT 6, 8, '뱅크시 사진전', '/react/images/performance/poster/exhibition/009.jpg' FROM dual
      UNION ALL
      SELECT 6, 9, '주술회전展', '/react/images/performance/poster/exhibition/010.jpg' FROM dual
      UNION ALL
      SELECT 6, 10, '백제문화전당 〈빛으로 잇는 시간〉', '/react/images/performance/poster/exhibition/011.jpg' FROM dual
      UNION ALL
      SELECT 7, 0, '강남아이즈 미디어 윈터페스타', '/react/images/performance/poster/festival/001.jpg' FROM dual
      UNION ALL
      SELECT 7, 1, '울산 성남동 눈꽃축제', '/react/images/performance/poster/festival/002.jpg' FROM dual
      UNION ALL
      SELECT 7, 2, '대천겨울바다사랑축제', '/react/images/performance/poster/festival/003.jpg' FROM dual
      UNION ALL
      SELECT 7, 3, '한강페스티벌', '/react/images/performance/poster/festival/004.jpg' FROM dual
      UNION ALL
      SELECT 7, 4, '청계천의 빛', '/react/images/performance/poster/festival/005.jpg' FROM dual
      UNION ALL
      SELECT 7, 5, '서울라이트 DDP 겨울', '/react/images/performance/poster/festival/006.png' FROM dual
      UNION ALL
      SELECT 7, 6, '함평 겨울빛축제', '/react/images/performance/poster/festival/007.jpg' FROM dual
      UNION ALL
      SELECT 7, 7, '운정호수공원 불꽃축제', '/react/images/performance/poster/festival/008.jpg' FROM dual
      UNION ALL
      SELECT 7, 8, '정미년 해맞이 행사 with 주문진 도깨비 불꽃 축제', '/react/images/performance/poster/festival/009.jpg' FROM dual
      UNION ALL
      SELECT 7, 9, '전주제야축제', '/react/images/performance/poster/festival/010.jpg' FROM dual
      UNION ALL
      SELECT 7, 10, '서천 마량진항 해넘이 해돋이 행사', '/react/images/performance/poster/festival/011.jpg' FROM dual
      UNION ALL
      SELECT 7, 11, '카운트다운 부산', '/react/images/performance/poster/festival/012.png' FROM dual
      UNION ALL
      SELECT 7, 12, '수성빛예술제', '/react/images/performance/poster/festival/013.jpg' FROM dual
      UNION ALL
      SELECT 7, 13, '서울라이트 광화문', '/react/images/performance/poster/festival/014.png' FROM dual
      UNION ALL
      SELECT 7, 14, '해운대 빛축제', '/react/images/performance/poster/festival/015.jpg' FROM dual
      UNION ALL
      SELECT 7, 15, '광복로 겨울빛 트리축제', '/react/images/performance/poster/festival/016.jpg' FROM dual
      UNION ALL
      SELECT 7, 16, '서울빛초롱축제', '/react/images/performance/poster/festival/017.jpg' FROM dual
      UNION ALL
      SELECT 7, 17, '얼음나라화천 산천어축제', '/react/images/performance/poster/festival/018.jpg' FROM dual
      UNION ALL
      SELECT 7, 18, '평창송어축제', '/react/images/performance/poster/festival/019.jpg' FROM dual
      UNION ALL
      SELECT 7, 19, '포천백운계곡 동장군축제', '/react/images/performance/poster/festival/020.jpg' FROM dual
      UNION ALL
      SELECT 7, 20, '온천천 빛축제', '/react/images/performance/poster/festival/021.jpg' FROM dual
      UNION ALL
      SELECT 7, 21, '철원 한탄강 얼음트레킹 축제', '/react/images/performance/poster/festival/022.jpg' FROM dual
      UNION ALL
      SELECT 7, 22, '양평빙송어축제', '/react/images/performance/poster/festival/023.jpg' FROM dual
  ) w
          JOIN (
      SELECT 1 AS genre_no, 16 AS work_count, 45 AS extra_count, 140 AS minutes_total, 96 AS age_months FROM dual
      UNION ALL
      SELECT 2, 16, 44, 120, 96 FROM dual
      UNION ALL
      SELECT 3, 16, 46, 95, 156 FROM dual
      UNION ALL
      SELECT 4, 16, 46, 110, 84 FROM dual
      UNION ALL
      SELECT 5, 16, 46, 60, 36 FROM dual
      UNION ALL
      SELECT 6, 11, 43, 75, 0 FROM dual
      UNION ALL
      SELECT 7, 23, 46, 180, 0 FROM dual
  ) c ON c.genre_no = w.genre_no
          CROSS JOIN (
      SELECT 0 AS leg FROM dual
      UNION ALL
      SELECT 1 FROM dual
      UNION ALL
      SELECT 2 FROM dual
      UNION ALL
      SELECT 3 FROM dual
  ) t
      ) a WHERE a.seq < a.extra_count
  ) p JOIN venue v ON v.venue_id = p.hall_id;

  INSERT INTO performance_session (session_id, performance_id, starts_at, ends_at, booking_opens_at,
      booking_closes_at, cancel_closes_at, max_tickets_per_member, status)
  SELECT sid, pid, show_time, (show_time + NUMTODSINTERVAL(duration_min, 'MINUTE')), open_time,
         (show_time + NUMTODSINTERVAL(-1, 'HOUR')), (show_time + NUMTODSINTERVAL(-1, 'DAY')), 2,
         CASE WHEN (show_time + NUMTODSINTERVAL(duration_min, 'MINUTE')) <= v_seed_now THEN 'COMPLETED' ELSE 'OPEN' END
  FROM (
      SELECT pid * 3 + slot.n AS sid, pid, duration_min,
             ((v_schedule_date + NUMTODSINTERVAL(day_no + slot.n, 'DAY')) + NUMTODSINTERVAL(start_min, 'MINUTE')) AS show_time,
             ((v_schedule_date + NUMTODSINTERVAL(day_no - 36 - MOD(pid, 9), 'DAY')) + NUMTODSINTERVAL(2 + MOD(pid, 4) * 2, 'HOUR')) AS open_time
      FROM (
          SELECT p.performance_id AS pid, p.running_minutes AS duration_min,

                 CASE WHEN p.performance_id < 1000 THEN 1 + (p.performance_id - 3) * 3
                      WHEN seq_no BETWEEN 12 AND 15 THEN -14 + (seq_no - 12) * 3
                      WHEN seq_no >= 36 THEN LEAST(89, 45 + (seq_no - 36) * 5)
                      WHEN seq_no < 12 THEN seq_no + 1
                      ELSE seq_no - 3 END AS day_no,
                 CASE p.category_id WHEN 5 THEN 120 WHEN 6 THEN 60 WHEN 7 THEN 240 ELSE 600 END
                     + MOD(p.performance_id, 3) * 30 AS start_min
          FROM (
              SELECT performance_id, category_id, running_minutes, MOD(performance_id, 100) AS seq_no
              FROM performance
              WHERE performance_id BETWEEN 3 AND 20 OR performance_id BETWEEN 1100 AND 1745
          ) p
      ) dateset
      CROSS JOIN (
      SELECT 0 AS n FROM dual
      UNION ALL
      SELECT 1 FROM dual
      UNION ALL
      SELECT 2 FROM dual
  ) slot
      WHERE pid < 1000 OR slot.n < 2
  ) schedule;

  INSERT INTO seat_grade (
      grade_id, performance_id, grade_name, sort_order, status, created_at, updated_at
  ) VALUES (
      1, 1, 'R석', 1, 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO seat_grade (
      grade_id, performance_id, grade_name, sort_order, status, created_at, updated_at
  ) VALUES (
      2, 2, 'R석', 1, 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );

  INSERT INTO discount_rule (
      discount_id, performance_id, discount_code, discount_name, discount_type, rate_pct, fixed_amount, valid_from, valid_until, status, created_at, updated_at
  ) VALUES (
      1, 1, 'LEGACY', '기존 사전 예매 10%', 'RATE', 10, NULL, (v_seed_now + NUMTODSINTERVAL(-3456000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(864000, 'SECOND')), 'INACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO discount_rule (
      discount_id, performance_id, discount_code, discount_name, discount_type, rate_pct, fixed_amount, valid_from, valid_until, status, created_at, updated_at
  ) VALUES (
      3, 1, 'EARLY', '조기예매 20%', 'RATE', 20, NULL, (v_seed_now + NUMTODSINTERVAL(-3456000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(864000, 'SECOND')), 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO discount_rule (
      discount_id, performance_id, discount_code, discount_name, discount_type, rate_pct, fixed_amount, valid_from, valid_until, status, created_at, updated_at
  ) VALUES (
      2, 1, 'FIXED', '정액 할인 5,000원', 'FIXED', NULL, 5000, (v_seed_now + NUMTODSINTERVAL(-3456000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(864000, 'SECOND')), 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );

  INSERT INTO transfer_policy (
      policy_id, performance_id, policy_version, allow_free, allow_paid, allow_designated, max_transfer_count, opens_at, closes_at, reissue_fee_amount, buyer_fee_amount, buyer_fee_rate_pct, seller_fee_amount, status, created_at, updated_at
  ) VALUES (
               1, 1, 1, 'Y', 'Y', 'Y', 1, (v_seed_now + NUMTODSINTERVAL(-3456000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(2505600, 'SECOND')), 0, 0, 10.00, 0, 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
           );
  INSERT INTO transfer_policy (
      policy_id, performance_id, policy_version, allow_free, allow_paid, allow_designated, max_transfer_count, opens_at, closes_at, reissue_fee_amount, buyer_fee_amount, buyer_fee_rate_pct, seller_fee_amount, status, created_at, updated_at
  ) VALUES (
               2, 2, 1, 'Y', 'Y', 'Y', 1, (v_seed_now + NUMTODSINTERVAL(-3456000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-950400, 'SECOND')), 0, 0, 0, 0, 'RETIRED', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
           );

  INSERT INTO cancellation_policy (
      policy_id, performance_id, policy_version, same_day_free, effective_from, status, created_at, updated_at
  ) VALUES (
      1, 1, 1, 'Y', (v_seed_now + NUMTODSINTERVAL(-4320000, 'SECOND')), 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO cancellation_policy (
      policy_id, performance_id, policy_version, same_day_free, effective_from, status, created_at, updated_at
  ) VALUES (
      2, 2, 1, 'Y', (v_seed_now + NUMTODSINTERVAL(-4320000, 'SECOND')), 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );

  INSERT INTO wishlist (
      wishlist_id, member_id, performance_id, created_at
  ) VALUES (
      1, 4, 1, (v_seed_now + NUMTODSINTERVAL(-172800, 'SECOND'))
  );
  INSERT INTO wishlist (
      wishlist_id, member_id, performance_id, created_at
  ) VALUES (
      2, 5, 1, (v_seed_now + NUMTODSINTERVAL(-172800, 'SECOND'))
  );

  INSERT INTO session_price (
      price_id, session_id, grade_id, base_amount, created_at, updated_at
  ) VALUES (
      1, 1, 1, 80000, (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO session_price (
      price_id, session_id, grade_id, base_amount, created_at, updated_at
  ) VALUES (
      2, 2, 2, 80000, (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );

  INSERT INTO reservation (
      reservation_id, reservation_no, member_id, session_id, cancel_policy_id, status, hold_expires_at, confirmed_at, created_at, updated_at, idempotency_key
  ) VALUES (
      1, 'DEV-R-0001', 3, 1, 1, 'CONFIRMED', (v_seed_now + NUMTODSINTERVAL(-431700, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-431880, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-432000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-431880, 'SECOND')), 'dev-reservation-1'
  );
  INSERT INTO reservation (
      reservation_id, reservation_no, member_id, session_id, cancel_policy_id, status, hold_expires_at, confirmed_at, created_at, updated_at, idempotency_key
  ) VALUES (
      2, 'DEV-R-0002', 5, 1, 1, 'CONFIRMED', (v_seed_now + NUMTODSINTERVAL(-431100, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-431280, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-431400, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-431280, 'SECOND')), 'dev-reservation-2'
  );
  INSERT INTO reservation (
      reservation_id, reservation_no, member_id, session_id, cancel_policy_id, status, hold_expires_at, confirmed_at, created_at, updated_at, idempotency_key
  ) VALUES (
      3, 'DEV-R-0003', 5, 1, 1, 'PENDING', (v_seed_now + NUMTODSINTERVAL(240, 'SECOND')), NULL, (v_seed_now + NUMTODSINTERVAL(-60, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-60, 'SECOND')), 'dev-reservation-3'
  );
  INSERT INTO reservation (
      reservation_id, reservation_no, member_id, session_id, cancel_policy_id, status, hold_expires_at, confirmed_at, created_at, updated_at, idempotency_key
  ) VALUES (
      4, 'DEV-R-0004', 6, 1, 1, 'CANCELLED', (v_seed_now + NUMTODSINTERVAL(-1295700, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-1295880, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-1296000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-863940, 'SECOND')), 'dev-reservation-4'
  );
  INSERT INTO reservation (
      reservation_id, reservation_no, member_id, session_id, cancel_policy_id, status, hold_expires_at, confirmed_at, created_at, updated_at, idempotency_key
  ) VALUES (
      5, 'DEV-R-0005', 6, 1, 1, 'EXPIRED', (v_seed_now + NUMTODSINTERVAL(-172500, 'SECOND')), NULL, (v_seed_now + NUMTODSINTERVAL(-172800, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-172500, 'SECOND')), 'dev-reservation-5'
  );
  INSERT INTO reservation (
      reservation_id, reservation_no, member_id, session_id, cancel_policy_id, status, hold_expires_at, confirmed_at, created_at, updated_at, idempotency_key
  ) VALUES (
      6, 'DEV-R-0006', 3, 2, 2, 'CONFIRMED', (v_seed_now + NUMTODSINTERVAL(-1727700, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-1727880, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-1728000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-1727880, 'SECOND')), 'dev-reservation-6'
  );

  INSERT INTO cancellation_fee_rule (
      rule_id, policy_id, days_before_min, days_before_max,
      fee_type, fee_rate_pct, fee_fixed_amount, created_at, updated_at
  ) VALUES (11, 1, 0, 0, 'RATE', 90, NULL, v_seed_now, v_seed_now);
  INSERT INTO cancellation_fee_rule (
      rule_id, policy_id, days_before_min, days_before_max,
      fee_type, fee_rate_pct, fee_fixed_amount, created_at, updated_at
  ) VALUES (12, 1, 10, NULL, 'RATE', 0, NULL, v_seed_now, v_seed_now);
  INSERT INTO cancellation_fee_rule (
      rule_id, policy_id, days_before_min, days_before_max,
      fee_type, fee_rate_pct, fee_fixed_amount, created_at, updated_at
  ) VALUES (13, 1, 1, 2, 'RATE', 30, NULL, v_seed_now, v_seed_now);
  INSERT INTO cancellation_fee_rule (
      rule_id, policy_id, days_before_min, days_before_max,
      fee_type, fee_rate_pct, fee_fixed_amount, created_at, updated_at
  ) VALUES (14, 1, 3, 6, 'RATE', 20, NULL, v_seed_now, v_seed_now);
  INSERT INTO cancellation_fee_rule (
      rule_id, policy_id, days_before_min, days_before_max,
      fee_type, fee_rate_pct, fee_fixed_amount, created_at, updated_at
  ) VALUES (15, 1, 7, 9, 'RATE', 10, NULL, v_seed_now, v_seed_now);
  INSERT INTO cancellation_fee_rule (
      rule_id, policy_id, days_before_min, days_before_max,
      fee_type, fee_rate_pct, fee_fixed_amount, created_at, updated_at
  ) VALUES (21, 2, 0, 0, 'RATE', 90, NULL, v_seed_now, v_seed_now);
  INSERT INTO cancellation_fee_rule (
      rule_id, policy_id, days_before_min, days_before_max,
      fee_type, fee_rate_pct, fee_fixed_amount, created_at, updated_at
  ) VALUES (22, 2, 10, NULL, 'RATE', 0, NULL, v_seed_now, v_seed_now);
  INSERT INTO cancellation_fee_rule (
      rule_id, policy_id, days_before_min, days_before_max,
      fee_type, fee_rate_pct, fee_fixed_amount, created_at, updated_at
  ) VALUES (23, 2, 1, 2, 'RATE', 30, NULL, v_seed_now, v_seed_now);
  INSERT INTO cancellation_fee_rule (
      rule_id, policy_id, days_before_min, days_before_max,
      fee_type, fee_rate_pct, fee_fixed_amount, created_at, updated_at
  ) VALUES (24, 2, 3, 6, 'RATE', 20, NULL, v_seed_now, v_seed_now);
  INSERT INTO cancellation_fee_rule (
      rule_id, policy_id, days_before_min, days_before_max,
      fee_type, fee_rate_pct, fee_fixed_amount, created_at, updated_at
  ) VALUES (25, 2, 7, 9, 'RATE', 10, NULL, v_seed_now, v_seed_now);

  INSERT INTO notice (
      notice_id, performance_id, session_id, author_id, title, content, status, published_at, created_at, updated_at
  ) VALUES (
      1, 1, NULL, 2, '샘플 공연 관람 안내', '예매·양도·입장 기능 개발용 공지입니다.', 'PUBLISHED', (v_seed_now + NUMTODSINTERVAL(-864000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );

  INSERT INTO session_seat (
      session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
  ) VALUES (
      1, 1, 1, 1, 'SOLD', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO session_seat (
      session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
  ) VALUES (
      2, 1, 2, 1, 'SOLD', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO session_seat (
      session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
  ) VALUES (
      3, 1, 3, 1, 'HELD', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO session_seat (
      session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
  ) VALUES (
      4, 1, 4, 1, 'AVAILABLE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO session_seat (
      session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
  ) VALUES (
      5, 1, 5, 1, 'AVAILABLE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO session_seat (
      session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
  ) VALUES (
      6, 1, 6, 1, 'SOLD', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO session_seat (
      session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
  ) VALUES (
      7, 1, 7, 1, 'AVAILABLE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO session_seat (
      session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
  ) VALUES (
      8, 1, 8, 1, 'BLOCKED', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO session_seat (
      session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
  ) VALUES (
      9, 2, 9, 2, 'SOLD', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );
  INSERT INTO session_seat (
      session_seat_id, session_id, seat_id, grade_id, status, created_at, updated_at
  ) VALUES (
      10, 2, 10, 2, 'AVAILABLE', (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-5184000, 'SECOND'))
  );

  INSERT INTO reservation_item (
      reservation_item_id, reservation_id, session_seat_id, discount_id, face_amount, discount_amount, booking_fee_amount, status, created_at, updated_at
  ) VALUES (
      1, 1, 1, NULL, 80000, 0, 0, 'VALID', (v_seed_now + NUMTODSINTERVAL(-432000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-431880, 'SECOND'))
  );
  INSERT INTO reservation_item (
      reservation_item_id, reservation_id, session_seat_id, discount_id, face_amount, discount_amount, booking_fee_amount, status, created_at, updated_at
  ) VALUES (
      2, 1, 2, 1, 80000, 8000, 0, 'VALID', (v_seed_now + NUMTODSINTERVAL(-432000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-431880, 'SECOND'))
  );
  INSERT INTO reservation_item (
      reservation_item_id, reservation_id, session_seat_id, discount_id, face_amount, discount_amount, booking_fee_amount, status, created_at, updated_at
  ) VALUES (
      3, 2, 6, NULL, 80000, 0, 0, 'VALID', (v_seed_now + NUMTODSINTERVAL(-431400, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-431280, 'SECOND'))
  );
  INSERT INTO reservation_item (
      reservation_item_id, reservation_id, session_seat_id, discount_id, face_amount, discount_amount, booking_fee_amount, status, created_at, updated_at
  ) VALUES (
      4, 3, 3, NULL, 80000, 0, 0, 'PENDING', (v_seed_now + NUMTODSINTERVAL(-60, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-60, 'SECOND'))
  );
  INSERT INTO reservation_item (
      reservation_item_id, reservation_id, session_seat_id, discount_id, face_amount, discount_amount, booking_fee_amount, status, created_at, updated_at
  ) VALUES (
      5, 4, 4, NULL, 80000, 0, 1000, 'CANCELLED', (v_seed_now + NUMTODSINTERVAL(-1296000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-863940, 'SECOND'))
  );
  INSERT INTO reservation_item (
      reservation_item_id, reservation_id, session_seat_id, discount_id, face_amount, discount_amount, booking_fee_amount, status, created_at, updated_at
  ) VALUES (
      6, 5, 5, NULL, 80000, 0, 0, 'EXPIRED', (v_seed_now + NUMTODSINTERVAL(-172800, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-172500, 'SECOND'))
  );
  INSERT INTO reservation_item (
      reservation_item_id, reservation_id, session_seat_id, discount_id, face_amount, discount_amount, booking_fee_amount, status, created_at, updated_at
  ) VALUES (
      7, 6, 9, NULL, 80000, 0, 0, 'VALID', (v_seed_now + NUMTODSINTERVAL(-1728000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-1727880, 'SECOND'))
  );

  INSERT INTO ticket (
      ticket_id, ticket_no, reservation_item_id, owner_member_id, status, issued_at, used_at, updated_at
  ) VALUES (
      1, 'DEV-T-0001', 1, 4, 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-431880, 'SECOND')), NULL, (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND'))
  );
  INSERT INTO ticket (
      ticket_id, ticket_no, reservation_item_id, owner_member_id, status, issued_at, used_at, updated_at
  ) VALUES (
      2, 'DEV-T-0002', 2, 3, 'LOCKED', (v_seed_now + NUMTODSINTERVAL(-431880, 'SECOND')), NULL, (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND'))
  );
  INSERT INTO ticket (
      ticket_id, ticket_no, reservation_item_id, owner_member_id, status, issued_at, used_at, updated_at
  ) VALUES (
      3, 'DEV-T-0003', 3, 5, 'LOCKED', (v_seed_now + NUMTODSINTERVAL(-431280, 'SECOND')), NULL, (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND'))
  );
  INSERT INTO ticket (
      ticket_id, ticket_no, reservation_item_id, owner_member_id, status, issued_at, used_at, updated_at
  ) VALUES (
      4, 'DEV-T-0004', 5, 6, 'VOID', (v_seed_now + NUMTODSINTERVAL(-1295880, 'SECOND')), NULL, (v_seed_now + NUMTODSINTERVAL(-863940, 'SECOND'))
  );
  INSERT INTO ticket (
      ticket_id, ticket_no, reservation_item_id, owner_member_id, status, issued_at, used_at, updated_at
  ) VALUES (
      5, 'DEV-T-0005', 7, 3, 'USED', (v_seed_now + NUMTODSINTERVAL(-1727880, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-864000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-864000, 'SECOND'))
  );

  INSERT INTO ticket_access_code (
      access_code_id, ticket_id, code_version, token_hash, status, issued_at, revoked_at, used_at
  ) VALUES (
      1, 1, 1, 'f44fd4202cf5b6aee1cf19eeba90c2d78c85ddc3a971bdce5c8136b100e5d6dd', 'REVOKED', (v_seed_now + NUMTODSINTERVAL(-431880, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND')), NULL
  );
  INSERT INTO ticket_access_code (
      access_code_id, ticket_id, code_version, token_hash, status, issued_at, revoked_at, used_at
  ) VALUES (
      2, 1, 2, 'H2-SEED-2', 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND')), NULL, NULL
  );
  INSERT INTO ticket_access_code (
      access_code_id, ticket_id, code_version, token_hash, status, issued_at, revoked_at, used_at
  ) VALUES (
      3, 2, 1, 'H2-SEED-3', 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-431880, 'SECOND')), NULL, NULL
  );
  INSERT INTO ticket_access_code (
      access_code_id, ticket_id, code_version, token_hash, status, issued_at, revoked_at, used_at
  ) VALUES (
      4, 3, 1, 'H2-SEED-4', 'ACTIVE', (v_seed_now + NUMTODSINTERVAL(-431280, 'SECOND')), NULL, NULL
  );
  INSERT INTO ticket_access_code (
      access_code_id, ticket_id, code_version, token_hash, status, issued_at, revoked_at, used_at
  ) VALUES (
      5, 4, 1, '121b5b7e747f3f6b17ccad91fee0eeb75b5bd8244c7f2ab9c48199c8b42ef636', 'REVOKED', (v_seed_now + NUMTODSINTERVAL(-1295880, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-863940, 'SECOND')), NULL
  );
  INSERT INTO ticket_access_code (
      access_code_id, ticket_id, code_version, token_hash, status, issued_at, revoked_at, used_at
  ) VALUES (
      6, 5, 1, '89c0e2a715e88832df768f26c043623ff96c9dff9dfa89209859bece68150a46', 'USED', (v_seed_now + NUMTODSINTERVAL(-1727880, 'SECOND')), NULL, (v_seed_now + NUMTODSINTERVAL(-864000, 'SECOND'))
  );

  INSERT INTO transfer_listing (
      seller_agreed_at, seller_terms_version, listing_id, ticket_id, seller_id, policy_id, matching_type, designated_member_id, price_cap_amount, asking_price, status, expires_at, created_at, updated_at
  ) VALUES (
      (v_seed_now + NUMTODSINTERVAL(-172800, 'SECOND')), '1.0', 1, 1, 3, 1, 'PUBLIC', NULL, 80000, 70000, 'CLOSED', (v_seed_now + NUMTODSINTERVAL(-84600, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-172800, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND'))
  );
  INSERT INTO transfer_listing (
      seller_agreed_at, seller_terms_version, listing_id, ticket_id, seller_id, policy_id, matching_type, designated_member_id, price_cap_amount, asking_price, status, expires_at, created_at, updated_at
  ) VALUES (
      (v_seed_now + NUMTODSINTERVAL(-1800, 'SECOND')), '1.2', 2, 2, 3, 1, 'PUBLIC', NULL, 72000, 60000, 'OPEN', (v_seed_now + NUMTODSINTERVAL(86400, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-1800, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-1800, 'SECOND'))
  );
  INSERT INTO transfer_listing (
      seller_agreed_at, seller_terms_version, listing_id, ticket_id, seller_id, policy_id, matching_type, designated_member_id, price_cap_amount, asking_price, status, expires_at, created_at, updated_at
  ) VALUES (
               (v_seed_now + NUMTODSINTERVAL(-1200, 'SECOND')), '1.2', 3, 3, 5, 1, 'DESIGNATED', 3, 80000, 80000, 'OPEN', (v_seed_now + NUMTODSINTERVAL(86400, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-1200, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-1200, 'SECOND'))
           );

  INSERT INTO review (
      review_id, ticket_id, rating, title, content, status, created_at, updated_at
  ) VALUES (
      1, 5, 5, '관람 완료 후기', '사용 완료된 티켓에 연결된 개발용 후기입니다.', 'PUBLISHED', (v_seed_now + NUMTODSINTERVAL(-777600, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-777600, 'SECOND'))
  );

  INSERT INTO transfer_order (
      buyer_agreed_at, buyer_terms_version, transfer_order_id, order_no, listing_id, buyer_id, sale_amount, buyer_fee_amount, seller_fee_amount, reissue_fee_amount, status, expires_at, accepted_at, completed_at, created_at, updated_at, idempotency_key
  ) VALUES (
      (v_seed_now + NUMTODSINTERVAL(-86700, 'SECOND')), '1.0', 1, 'DEV-O-0001', 1, 4, 70000, 500, 1000, 500, 'COMPLETED', (v_seed_now + NUMTODSINTERVAL(-85200, 'SECOND')), NULL, (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-86700, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND')), 'dev-transfer-1'
  );
  INSERT INTO transfer_order (
      buyer_agreed_at, buyer_terms_version, transfer_order_id, order_no, listing_id, buyer_id, sale_amount, buyer_fee_amount, seller_fee_amount, reissue_fee_amount, status, expires_at, accepted_at, completed_at, created_at, updated_at, idempotency_key
  ) VALUES (
               NULL, NULL, 2, 'DEV-O-0002', 3, 3, 80000, 8000, 0, 0, 'PENDING_ACCEPTANCE', (v_seed_now + NUMTODSINTERVAL(86400, 'SECOND')), NULL, NULL, (v_seed_now + NUMTODSINTERVAL(-1200, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-1200, 'SECOND')), 'dev-transfer-2'
           );

  INSERT INTO ticket_transfer_history (
      event_id, transfer_order_id, ticket_id, from_member_id, to_member_id, old_access_code_id, new_access_code_id, occurred_at
  ) VALUES (
      1, 1, 1, 3, 4, 1, 2, (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND'))
  );

  INSERT INTO transfer_status_history (
      history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
  ) VALUES (
      1, 1, NULL, NULL, 'OPEN', 'REGISTERED', 3, (v_seed_now + NUMTODSINTERVAL(-172800, 'SECOND'))
  );
  INSERT INTO transfer_status_history (
      history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
  ) VALUES (
      2, 1, NULL, 'OPEN', 'LOCKED', 'BUYER_RESERVED', 4, (v_seed_now + NUMTODSINTERVAL(-86700, 'SECOND'))
  );
  INSERT INTO transfer_status_history (
      history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
  ) VALUES (
      3, NULL, 1, NULL, 'PENDING_PAYMENT', 'ORDER_CREATED', 4, (v_seed_now + NUMTODSINTERVAL(-86700, 'SECOND'))
  );
  INSERT INTO transfer_status_history (
      history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
  ) VALUES (
      4, NULL, 1, 'PENDING_PAYMENT', 'PAID', 'PAYMENT_APPROVED', 4, (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND'))
  );
  INSERT INTO transfer_status_history (
      history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
  ) VALUES (
      5, NULL, 1, 'PAID', 'COMPLETED', 'OWNERSHIP_TRANSFERRED', 4, (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND'))
  );
  INSERT INTO transfer_status_history (
      history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
  ) VALUES (
      6, 1, NULL, 'LOCKED', 'CLOSED', 'TRANSFER_COMPLETED', 4, (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND'))
  );
  INSERT INTO transfer_status_history (
      history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
  ) VALUES (
      7, 2, NULL, NULL, 'OPEN', 'REGISTERED', 3, (v_seed_now + NUMTODSINTERVAL(-1800, 'SECOND'))
  );
  INSERT INTO transfer_status_history (
      history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
  ) VALUES (
      8, 3, NULL, NULL, 'OPEN', 'REGISTERED', 5, (v_seed_now + NUMTODSINTERVAL(-1200, 'SECOND'))
  );
  INSERT INTO transfer_status_history (
      history_id, listing_id, transfer_order_id, from_status, to_status, reason_code, actor_id, occurred_at
  ) VALUES (
      10, NULL, 2, NULL, 'PENDING_ACCEPTANCE', 'DESIGNATED_INVITATION', 5, (v_seed_now + NUMTODSINTERVAL(-1200, 'SECOND'))
  );

  INSERT INTO cancellation (
      cancellation_id, cancellation_no, reservation_id, transfer_order_id, requested_by, reason_code, reason_detail, status, idempotency_key, completed_at, created_at, updated_at
  ) VALUES (
      1, 'DEV-C-0001', 4, NULL, 6, 'USER_REQUEST', '개발용 전체 취소 사례', 'COMPLETED', 'dev-cancel-1', (v_seed_now + NUMTODSINTERVAL(-863940, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-864000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-863940, 'SECOND'))
  );

  INSERT INTO payment (
      payment_id, payment_no, reservation_id, transfer_order_id, payer_member_id, payment_method, amount, status, idempotency_key, provider_transaction_id, failure_code, approved_at, created_at, updated_at
  ) VALUES (
      1, 'DEV-P-0001', 1, NULL, 3, 'CARD', 152000, 'APPROVED', 'dev-payment-1', 'MOCK-P-1', NULL, (v_seed_now + NUMTODSINTERVAL(-431880, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-431940, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-431880, 'SECOND'))
  );
  INSERT INTO payment (
      payment_id, payment_no, reservation_id, transfer_order_id, payer_member_id, payment_method, amount, status, idempotency_key, provider_transaction_id, failure_code, approved_at, created_at, updated_at
  ) VALUES (
      2, 'DEV-P-0002', 2, NULL, 5, 'CARD', 80000, 'APPROVED', 'dev-payment-2', 'MOCK-P-2', NULL, (v_seed_now + NUMTODSINTERVAL(-431280, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-431340, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-431280, 'SECOND'))
  );
  INSERT INTO payment (
      payment_id, payment_no, reservation_id, transfer_order_id, payer_member_id, payment_method, amount, status, idempotency_key, provider_transaction_id, failure_code, approved_at, created_at, updated_at
  ) VALUES (
      3, 'DEV-P-0003', 4, NULL, 6, 'CARD', 81000, 'APPROVED', 'dev-payment-3', 'MOCK-P-3', NULL, (v_seed_now + NUMTODSINTERVAL(-1295880, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-1295940, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-1295880, 'SECOND'))
  );
  INSERT INTO payment (
      payment_id, payment_no, reservation_id, transfer_order_id, payer_member_id, payment_method, amount, status, idempotency_key, provider_transaction_id, failure_code, approved_at, created_at, updated_at
  ) VALUES (
      4, 'DEV-P-0004', 6, NULL, 3, 'CARD', 80000, 'APPROVED', 'dev-payment-4', 'MOCK-P-4', NULL, (v_seed_now + NUMTODSINTERVAL(-1727880, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-1727940, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-1727880, 'SECOND'))
  );
  INSERT INTO payment (
      payment_id, payment_no, reservation_id, transfer_order_id, payer_member_id, payment_method, amount, status, idempotency_key, provider_transaction_id, failure_code, approved_at, created_at, updated_at
  ) VALUES (
      5, 'DEV-P-0005', NULL, 1, 4, 'CARD', 71000, 'APPROVED', 'dev-payment-5', 'MOCK-P-5', NULL, (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-86460, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND'))
  );

  INSERT INTO settlement_account (settlement_account_id, member_id, bank_code, account_number, account_holder, status, verified_at, created_at, updated_at)
  SELECT member_id, member_id, '004', 'MOCK-SEED-' || member_id || '-0001', member_name, 'VERIFIED', v_seed_now, v_seed_now, v_seed_now
  FROM member WHERE member_id IN (3, 5);

  INSERT INTO settlement (
      settlement_account_id, idempotency_key, settlement_id, transfer_order_id, net_amount, status, payable_at, hold_reason, paid_at, created_at, updated_at
  ) VALUES (
      3, 'seed-payout-1', 1, 1, 69000, 'HELD', (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND')), '정산 계좌 확인 대기', NULL, (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-600, 'SECOND'))
  );

  INSERT INTO inquiry (
      inquiry_id, member_id, category_code, reservation_id, transfer_order_id, title, content, status, created_at, updated_at
  ) VALUES (
      1, 3, 'BOOKING', 1, NULL, '개별 티켓 양도 문의', '두 장 중 한 장만 양도한 상태를 확인하고 싶습니다.', 'ANSWERED', (v_seed_now + NUMTODSINTERVAL(-86100, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-85800, 'SECOND'))
  );

  INSERT INTO cancellation_item (
      cancellation_item_id, cancellation_id, reservation_item_id, refundable_base_amount, cancel_fee_amount, created_at
  ) VALUES (
      1, 1, 5, 81000, 0, (v_seed_now + NUMTODSINTERVAL(-864000, 'SECOND'))
  );

  INSERT INTO payment_history (
      event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
  ) VALUES (
      11, 1, 'REQUESTED', NULL, 'PENDING', 'MOCK_REQUESTED', 'MOCK-E-1-REQUEST', (v_seed_now + NUMTODSINTERVAL(-431940, 'SECOND'))
  );
  INSERT INTO payment_history (
      event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
  ) VALUES (
      12, 1, 'APPROVED', 'PENDING', 'APPROVED', 'MOCK_APPROVED', 'MOCK-E-1-APPROVE', (v_seed_now + NUMTODSINTERVAL(-431880, 'SECOND'))
  );
  INSERT INTO payment_history (
      event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
  ) VALUES (
      21, 2, 'REQUESTED', NULL, 'PENDING', 'MOCK_REQUESTED', 'MOCK-E-2-REQUEST', (v_seed_now + NUMTODSINTERVAL(-431340, 'SECOND'))
  );
  INSERT INTO payment_history (
      event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
  ) VALUES (
      22, 2, 'APPROVED', 'PENDING', 'APPROVED', 'MOCK_APPROVED', 'MOCK-E-2-APPROVE', (v_seed_now + NUMTODSINTERVAL(-431280, 'SECOND'))
  );
  INSERT INTO payment_history (
      event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
  ) VALUES (
      31, 3, 'REQUESTED', NULL, 'PENDING', 'MOCK_REQUESTED', 'MOCK-E-3-REQUEST', (v_seed_now + NUMTODSINTERVAL(-1295940, 'SECOND'))
  );
  INSERT INTO payment_history (
      event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
  ) VALUES (
      32, 3, 'APPROVED', 'PENDING', 'APPROVED', 'MOCK_APPROVED', 'MOCK-E-3-APPROVE', (v_seed_now + NUMTODSINTERVAL(-1295880, 'SECOND'))
  );
  INSERT INTO payment_history (
      event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
  ) VALUES (
      41, 4, 'REQUESTED', NULL, 'PENDING', 'MOCK_REQUESTED', 'MOCK-E-4-REQUEST', (v_seed_now + NUMTODSINTERVAL(-1727940, 'SECOND'))
  );
  INSERT INTO payment_history (
      event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
  ) VALUES (
      42, 4, 'APPROVED', 'PENDING', 'APPROVED', 'MOCK_APPROVED', 'MOCK-E-4-APPROVE', (v_seed_now + NUMTODSINTERVAL(-1727880, 'SECOND'))
  );
  INSERT INTO payment_history (
      event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
  ) VALUES (
      51, 5, 'REQUESTED', NULL, 'PENDING', 'MOCK_REQUESTED', 'MOCK-E-5-REQUEST', (v_seed_now + NUMTODSINTERVAL(-86460, 'SECOND'))
  );
  INSERT INTO payment_history (
      event_id, payment_id, event_type, from_status, to_status, result_code, provider_event_ref, occurred_at
  ) VALUES (
      52, 5, 'APPROVED', 'PENDING', 'APPROVED', 'MOCK_APPROVED', 'MOCK-E-5-APPROVE', (v_seed_now + NUMTODSINTERVAL(-86400, 'SECOND'))
  );

  INSERT INTO refund (
      refund_id, refund_no, cancellation_id, payment_id, amount, status, idempotency_key, provider_refund_id, failure_code, completed_at, created_at, updated_at
  ) VALUES (
      1, 'DEV-F-0001', 1, 3, 81000, 'COMPLETED', 'dev-refund-1', 'MOCK-F-1', NULL, (v_seed_now + NUMTODSINTERVAL(-863940, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-864000, 'SECOND')), (v_seed_now + NUMTODSINTERVAL(-863940, 'SECOND'))
  );

  INSERT INTO inquiry_reply (
      reply_id, inquiry_id, author_id, content, created_at
  ) VALUES (
      1, 1, 1, '1번 티켓은 양도되었으며 2번 티켓은 원소유자에게 남아 있습니다.', (v_seed_now + NUMTODSINTERVAL(-85800, 'SECOND'))
  );

  UPDATE venue SET venue_name = CASE venue_id WHEN 110 THEN '세종대극장'
      WHEN 130 THEN '세종M씨어터' ELSE '세종체임버홀' END,
      address = '서울특별시 종로구 세종대로 175',
      description = '세종문화회관 공식 좌석배치도 기준 · 공연 일정은 시연용입니다.'
  WHERE venue_id IN (110,130,140);

  UPDATE venue SET venue_name = CASE WHEN venue_id = 113 THEN '인천문화예술회관 대공연장'
      ELSE '인천문화예술회관 소공연장' END, address = '인천광역시 남동구 예술로 149',
      description = '인천문화예술회관 공식 좌석배치도 기준 · 공연 일정은 시연용입니다.'
  WHERE venue_id IN (113,133);

  UPDATE venue SET venue_name = CASE WHEN venue_id = 114 THEN '대전예술의전당 아트홀'
      ELSE '대전예술의전당 앙상블홀' END, address = '대전광역시 서구 둔산대로 135',
      description = '대전예술의전당 좌석도 기준 · 공연 일정은 시연용입니다.'
  WHERE venue_id IN (114,134);

  UPDATE venue SET venue_name = CASE WHEN venue_id = 135 THEN '광주예술의전당 소극장'
      ELSE '경기아트센터 소극장' END,
      address = CASE WHEN venue_id = 135 THEN '광주광역시 북구 북문대로 60' ELSE '경기도 수원시 팔달구 효원로307번길 20' END,
      description = '공식 좌석배치도 기준 · 공연 일정은 시연용입니다.'
  WHERE venue_id IN (135,136);

  UPDATE venue SET venue_name = CASE venue_id WHEN 111 THEN '부산문화회관 대극장'
      WHEN 131 THEN '부산문화회관 중극장' WHEN 141 THEN '부산문화회관 챔버홀'
      ELSE '부산문화회관 사랑채극장' END,
      address = '부산광역시 남구 유엔평화로76번길 1',
      description = '공식 좌석배치도 기준 · 공연 일정은 시연용입니다.'
  WHERE venue_id IN (111,131,141,151);

  -- 13개 공연장 좌석 배치 (총 1,142개 구간)
  INSERT INTO seat (venue_id, floor_label, section_name, row_label, seat_number)
  SELECT layout.vid, layout.fl, layout.zone_code, layout.row_code, CAST(layout.first_no + n.x AS VARCHAR2(40))
  FROM (
      SELECT 111 AS vid, '1' AS fl, 'A' AS zone_code, '1' AS row_code, 1 AS first_no, 11 AS qty FROM dual
      UNION ALL
      SELECT 111, '1', 'A', '2', 1, 12 FROM dual
      UNION ALL
      SELECT 111, '1', 'A', '3', 1, 12 FROM dual
      UNION ALL
      SELECT 111, '1', 'A', '4', 1, 13 FROM dual
      UNION ALL
      SELECT 111, '1', 'A', '5', 1, 14 FROM dual
      UNION ALL
      SELECT 111, '1', 'A', '6', 1, 14 FROM dual
      UNION ALL
      SELECT 111, '1', 'A', '7', 1, 10 FROM dual
      UNION ALL
      SELECT 111, '1', 'A', '8', 1, 11 FROM dual
      UNION ALL
      SELECT 111, '1', 'A', '9', 1, 12 FROM dual
      UNION ALL
      SELECT 111, '1', 'A', '10', 1, 12 FROM dual
      UNION ALL
      SELECT 111, '1', 'A', '11', 1, 13 FROM dual
      UNION ALL
      SELECT 111, '1', 'A', '12', 1, 14 FROM dual
      UNION ALL
      SELECT 111, '1', 'A', '13', 1, 14 FROM dual
      UNION ALL
      SELECT 111, '1', 'A', '14', 1, 15 FROM dual
      UNION ALL
      SELECT 111, '1', 'A', '15', 1, 15 FROM dual
      UNION ALL
      SELECT 111, '1', 'A', '16', 1, 16 FROM dual
      UNION ALL
      SELECT 111, '1', 'A', '17', 1, 16 FROM dual
      UNION ALL
      SELECT 111, '1', 'A', '18', 1, 16 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '1', 1, 11 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '2', 1, 12 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '3', 1, 12 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '4', 1, 13 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '5', 1, 14 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '6', 1, 14 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '7', 1, 10 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '8', 1, 11 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '9', 1, 12 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '10', 1, 12 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '11', 1, 13 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '12', 1, 14 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '13', 1, 14 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '14', 1, 15 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '15', 1, 15 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '16', 1, 16 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '17', 1, 16 FROM dual
      UNION ALL
      SELECT 111, '1', 'C', '18', 1, 16 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '1', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '2', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '3', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '4', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '5', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '6', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '7', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '8', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '9', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '10', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '11', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '12', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '13', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '14', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '15', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '16', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '17', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'B', '18', 1, 18 FROM dual
      UNION ALL
      SELECT 111, '1', 'W', '1', 1, 14 FROM dual
      UNION ALL
      SELECT 111, '2', 'A', '1', 1, 5 FROM dual
      UNION ALL
      SELECT 111, '2', 'A', '2', 1, 6 FROM dual
      UNION ALL
      SELECT 111, '2', 'A', '3', 1, 7 FROM dual
      UNION ALL
      SELECT 111, '2', 'A', '4', 1, 7 FROM dual
      UNION ALL
      SELECT 111, '2', 'A', '5', 1, 8 FROM dual
      UNION ALL
      SELECT 111, '2', 'A', '6', 1, 8 FROM dual
      UNION ALL
      SELECT 111, '2', 'A', '7', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'A', '8', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'A', '9', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'A', '10', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'A', '11', 1, 4 FROM dual
      UNION ALL
      SELECT 111, '2', 'A', '12', 1, 4 FROM dual
      UNION ALL
      SELECT 111, '2', 'A', '13', 1, 4 FROM dual
      UNION ALL
      SELECT 111, '2', 'A', '14', 1, 4 FROM dual
      UNION ALL
      SELECT 111, '2', 'A', '15', 1, 4 FROM dual
      UNION ALL
      SELECT 111, '2', 'E', '1', 1, 5 FROM dual
      UNION ALL
      SELECT 111, '2', 'E', '2', 1, 6 FROM dual
      UNION ALL
      SELECT 111, '2', 'E', '3', 1, 7 FROM dual
      UNION ALL
      SELECT 111, '2', 'E', '4', 1, 7 FROM dual
      UNION ALL
      SELECT 111, '2', 'E', '5', 1, 8 FROM dual
      UNION ALL
      SELECT 111, '2', 'E', '6', 1, 8 FROM dual
      UNION ALL
      SELECT 111, '2', 'E', '7', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'E', '8', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'E', '9', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'E', '10', 1, 9 FROM dual
  ) layout
  CROSS JOIN (SELECT LEVEL + (-1) AS x FROM dual CONNECT BY LEVEL <= 38) n WHERE n.x < layout.qty;

  INSERT INTO seat (venue_id, floor_label, section_name, row_label, seat_number)
  SELECT layout.vid, layout.fl, layout.zone_code, layout.row_code, CAST(layout.first_no + n.x AS VARCHAR2(40))
  FROM (
      SELECT 111 AS vid, '2' AS fl, 'E' AS zone_code, '11' AS row_code, 1 AS first_no, 4 AS qty FROM dual
      UNION ALL
      SELECT 111, '2', 'E', '12', 1, 4 FROM dual
      UNION ALL
      SELECT 111, '2', 'E', '13', 1, 4 FROM dual
      UNION ALL
      SELECT 111, '2', 'E', '14', 1, 4 FROM dual
      UNION ALL
      SELECT 111, '2', 'E', '15', 1, 4 FROM dual
      UNION ALL
      SELECT 111, '2', 'B', '1', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'B', '2', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'B', '3', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'B', '4', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'B', '5', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'B', '6', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'B', '7', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'B', '8', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'B', '9', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'B', '10', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'B', '11', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'B', '12', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'B', '13', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'B', '14', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'B', '15', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'C', '1', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'C', '2', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'C', '3', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'C', '4', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'C', '5', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'C', '6', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'C', '7', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'C', '8', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'C', '9', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'C', '10', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'C', '11', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'C', '12', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'C', '13', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'C', '14', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'C', '15', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'D', '1', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'D', '2', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'D', '3', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'D', '4', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'D', '5', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'D', '6', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'D', '7', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'D', '8', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'D', '9', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'D', '10', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'D', '11', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'D', '12', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'D', '13', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'D', '14', 1, 9 FROM dual
      UNION ALL
      SELECT 111, '2', 'D', '15', 1, 9 FROM dual
      UNION ALL
      SELECT 131, '1', 'A', '1', 1, 9 FROM dual
      UNION ALL
      SELECT 131, '1', 'A', '2', 1, 10 FROM dual
      UNION ALL
      SELECT 131, '1', 'A', '3', 1, 10 FROM dual
      UNION ALL
      SELECT 131, '1', 'A', '4', 1, 11 FROM dual
      UNION ALL
      SELECT 131, '1', 'A', '5', 1, 11 FROM dual
      UNION ALL
      SELECT 131, '1', 'A', '6', 1, 12 FROM dual
      UNION ALL
      SELECT 131, '1', 'A', '7', 1, 13 FROM dual
      UNION ALL
      SELECT 131, '1', 'A', '8', 1, 13 FROM dual
      UNION ALL
      SELECT 131, '1', 'A', '9', 1, 14 FROM dual
      UNION ALL
      SELECT 131, '1', 'A', '10', 1, 11 FROM dual
      UNION ALL
      SELECT 131, '1', 'C', '1', 1, 9 FROM dual
      UNION ALL
      SELECT 131, '1', 'C', '2', 1, 10 FROM dual
      UNION ALL
      SELECT 131, '1', 'C', '3', 1, 10 FROM dual
      UNION ALL
      SELECT 131, '1', 'C', '4', 1, 11 FROM dual
      UNION ALL
      SELECT 131, '1', 'C', '5', 1, 11 FROM dual
      UNION ALL
      SELECT 131, '1', 'C', '6', 1, 12 FROM dual
      UNION ALL
      SELECT 131, '1', 'C', '7', 1, 13 FROM dual
      UNION ALL
      SELECT 131, '1', 'C', '8', 1, 13 FROM dual
      UNION ALL
      SELECT 131, '1', 'C', '9', 1, 14 FROM dual
      UNION ALL
      SELECT 131, '1', 'C', '10', 1, 11 FROM dual
      UNION ALL
      SELECT 131, '1', 'B', '1', 1, 14 FROM dual
      UNION ALL
      SELECT 131, '1', 'B', '2', 1, 14 FROM dual
      UNION ALL
      SELECT 131, '1', 'B', '3', 1, 15 FROM dual
      UNION ALL
      SELECT 131, '1', 'B', '4', 1, 15 FROM dual
      UNION ALL
      SELECT 131, '1', 'B', '5', 1, 15 FROM dual
      UNION ALL
      SELECT 131, '1', 'B', '6', 1, 16 FROM dual
      UNION ALL
      SELECT 131, '1', 'B', '7', 1, 16 FROM dual
      UNION ALL
      SELECT 131, '1', 'B', '8', 1, 16 FROM dual
      UNION ALL
      SELECT 131, '1', 'B', '9', 1, 17 FROM dual
      UNION ALL
      SELECT 131, '1', 'B', '10', 1, 17 FROM dual
  ) layout
  CROSS JOIN (SELECT LEVEL + (-1) AS x FROM dual CONNECT BY LEVEL <= 38) n WHERE n.x < layout.qty;

  INSERT INTO seat (venue_id, floor_label, section_name, row_label, seat_number)
  SELECT layout.vid, layout.fl, layout.zone_code, layout.row_code, CAST(layout.first_no + n.x AS VARCHAR2(40))
  FROM (
      SELECT 131 AS vid, '1' AS fl, 'B' AS zone_code, '11' AS row_code, 1 AS first_no, 17 AS qty FROM dual
      UNION ALL
      SELECT 131, '1', 'B', '12', 1, 17 FROM dual
      UNION ALL
      SELECT 131, '1', 'W', '1', 1, 8 FROM dual
      UNION ALL
      SELECT 131, '2', 'A', '1', 1, 9 FROM dual
      UNION ALL
      SELECT 131, '2', 'A', '2', 1, 8 FROM dual
      UNION ALL
      SELECT 131, '2', 'A', '3', 1, 8 FROM dual
      UNION ALL
      SELECT 131, '2', 'A', '4', 1, 8 FROM dual
      UNION ALL
      SELECT 131, '2', 'A', '5', 1, 8 FROM dual
      UNION ALL
      SELECT 131, '2', 'A', '6', 1, 8 FROM dual
      UNION ALL
      SELECT 131, '2', 'A', '7', 1, 8 FROM dual
      UNION ALL
      SELECT 131, '2', 'E', '1', 1, 9 FROM dual
      UNION ALL
      SELECT 131, '2', 'E', '2', 1, 8 FROM dual
      UNION ALL
      SELECT 131, '2', 'E', '3', 1, 8 FROM dual
      UNION ALL
      SELECT 131, '2', 'E', '4', 1, 8 FROM dual
      UNION ALL
      SELECT 131, '2', 'E', '5', 1, 8 FROM dual
      UNION ALL
      SELECT 131, '2', 'E', '6', 1, 8 FROM dual
      UNION ALL
      SELECT 131, '2', 'E', '7', 1, 8 FROM dual
      UNION ALL
      SELECT 131, '2', 'B', '1', 1, 9 FROM dual
      UNION ALL
      SELECT 131, '2', 'B', '2', 1, 10 FROM dual
      UNION ALL
      SELECT 131, '2', 'B', '3', 1, 10 FROM dual
      UNION ALL
      SELECT 131, '2', 'B', '4', 1, 11 FROM dual
      UNION ALL
      SELECT 131, '2', 'B', '5', 1, 11 FROM dual
      UNION ALL
      SELECT 131, '2', 'B', '6', 1, 12 FROM dual
      UNION ALL
      SELECT 131, '2', 'B', '7', 1, 12 FROM dual
      UNION ALL
      SELECT 131, '2', 'D', '1', 1, 9 FROM dual
      UNION ALL
      SELECT 131, '2', 'D', '2', 1, 10 FROM dual
      UNION ALL
      SELECT 131, '2', 'D', '3', 1, 10 FROM dual
      UNION ALL
      SELECT 131, '2', 'D', '4', 1, 11 FROM dual
      UNION ALL
      SELECT 131, '2', 'D', '5', 1, 11 FROM dual
      UNION ALL
      SELECT 131, '2', 'D', '6', 1, 12 FROM dual
      UNION ALL
      SELECT 131, '2', 'D', '7', 1, 12 FROM dual
      UNION ALL
      SELECT 131, '2', 'C', '1', 1, 9 FROM dual
      UNION ALL
      SELECT 131, '2', 'C', '2', 1, 10 FROM dual
      UNION ALL
      SELECT 131, '2', 'C', '3', 1, 10 FROM dual
      UNION ALL
      SELECT 131, '2', 'C', '4', 1, 11 FROM dual
      UNION ALL
      SELECT 131, '2', 'C', '5', 1, 11 FROM dual
      UNION ALL
      SELECT 131, '2', 'C', '6', 1, 12 FROM dual
      UNION ALL
      SELECT 131, '2', 'C', '7', 1, 12 FROM dual
      UNION ALL
      SELECT 131, '2', 'C', '8', 1, 9 FROM dual
      UNION ALL
      SELECT 131, '2', 'C', '9', 1, 10 FROM dual
      UNION ALL
      SELECT 151, '1', 'A', '1', 1, 2 FROM dual
      UNION ALL
      SELECT 151, '1', 'A', '2', 1, 7 FROM dual
      UNION ALL
      SELECT 151, '1', 'A', '3', 1, 15 FROM dual
      UNION ALL
      SELECT 151, '1', 'A', '4', 1, 16 FROM dual
      UNION ALL
      SELECT 151, '1', 'A', '5', 1, 17 FROM dual
      UNION ALL
      SELECT 151, '1', 'A', '6', 1, 19 FROM dual
      UNION ALL
      SELECT 151, '1', 'A', '7', 1, 11 FROM dual
      UNION ALL
      SELECT 151, '1', 'A', '8', 1, 7 FROM dual
      UNION ALL
      SELECT 151, '1', 'C', '1', 1, 2 FROM dual
      UNION ALL
      SELECT 151, '1', 'C', '2', 1, 7 FROM dual
      UNION ALL
      SELECT 151, '1', 'C', '3', 1, 15 FROM dual
      UNION ALL
      SELECT 151, '1', 'C', '4', 1, 16 FROM dual
      UNION ALL
      SELECT 151, '1', 'C', '5', 1, 17 FROM dual
      UNION ALL
      SELECT 151, '1', 'C', '6', 1, 19 FROM dual
      UNION ALL
      SELECT 151, '1', 'C', '7', 1, 11 FROM dual
      UNION ALL
      SELECT 151, '1', 'C', '8', 1, 7 FROM dual
      UNION ALL
      SELECT 151, '1', 'B', '1', 1, 8 FROM dual
      UNION ALL
      SELECT 151, '1', 'B', '2', 1, 10 FROM dual
      UNION ALL
      SELECT 151, '1', 'B', '3', 1, 12 FROM dual
      UNION ALL
      SELECT 151, '1', 'B', '4', 1, 14 FROM dual
      UNION ALL
      SELECT 151, '1', 'B', '5', 1, 16 FROM dual
      UNION ALL
      SELECT 151, '1', 'B', '6', 1, 18 FROM dual
      UNION ALL
      SELECT 151, '1', 'B', '7', 1, 20 FROM dual
      UNION ALL
      SELECT 151, '1', 'B', '8', 1, 22 FROM dual
      UNION ALL
      SELECT 151, '1', 'W', '1', 1, 4 FROM dual
      UNION ALL
      SELECT 141, '1', 'A', '1', 1, 3 FROM dual
      UNION ALL
      SELECT 141, '1', 'A', '2', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'A', '3', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'A', '4', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'A', '5', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'A', '6', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'A', '7', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'A', '8', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'A', '9', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'A', '10', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'A', '11', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'B', '1', 1, 15 FROM dual
      UNION ALL
      SELECT 141, '1', 'B', '2', 1, 15 FROM dual
      UNION ALL
      SELECT 141, '1', 'B', '3', 1, 15 FROM dual
      UNION ALL
      SELECT 141, '1', 'B', '4', 1, 15 FROM dual
  ) layout
  CROSS JOIN (SELECT LEVEL + (-1) AS x FROM dual CONNECT BY LEVEL <= 38) n WHERE n.x < layout.qty;

  INSERT INTO seat (venue_id, floor_label, section_name, row_label, seat_number)
  SELECT layout.vid, layout.fl, layout.zone_code, layout.row_code, CAST(layout.first_no + n.x AS VARCHAR2(40))
  FROM (
      SELECT 141 AS vid, '1' AS fl, 'B' AS zone_code, '5' AS row_code, 1 AS first_no, 15 AS qty FROM dual
      UNION ALL
      SELECT 141, '1', 'B', '6', 1, 15 FROM dual
      UNION ALL
      SELECT 141, '1', 'B', '7', 1, 15 FROM dual
      UNION ALL
      SELECT 141, '1', 'B', '8', 1, 15 FROM dual
      UNION ALL
      SELECT 141, '1', 'B', '9', 1, 15 FROM dual
      UNION ALL
      SELECT 141, '1', 'B', '10', 1, 15 FROM dual
      UNION ALL
      SELECT 141, '1', 'B', '11', 1, 15 FROM dual
      UNION ALL
      SELECT 141, '1', 'C', '2', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'C', '3', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'C', '4', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'C', '5', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'C', '6', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'C', '7', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'C', '8', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'C', '9', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'C', '10', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'C', '11', 1, 6 FROM dual
      UNION ALL
      SELECT 141, '1', 'W', '1', 1, 4 FROM dual
      UNION ALL
      SELECT 141, '1', 'D', '1', 1, 10 FROM dual
      UNION ALL
      SELECT 141, '1', 'D', '2', 1, 11 FROM dual
      UNION ALL
      SELECT 141, '1', 'D', '3', 1, 8 FROM dual
      UNION ALL
      SELECT 141, '1', 'D', '4', 1, 8 FROM dual
      UNION ALL
      SELECT 141, '1', 'D', '5', 1, 8 FROM dual
      UNION ALL
      SELECT 141, '1', 'D', '6', 1, 8 FROM dual
      UNION ALL
      SELECT 141, '1', 'D', '7', 1, 8 FROM dual
      UNION ALL
      SELECT 141, '1', 'E', '1', 1, 10 FROM dual
      UNION ALL
      SELECT 141, '1', 'E', '2', 1, 11 FROM dual
      UNION ALL
      SELECT 141, '1', 'E', '3', 1, 8 FROM dual
      UNION ALL
      SELECT 141, '1', 'E', '4', 1, 8 FROM dual
      UNION ALL
      SELECT 141, '1', 'E', '5', 1, 8 FROM dual
      UNION ALL
      SELECT 141, '1', 'E', '6', 1, 8 FROM dual
      UNION ALL
      SELECT 141, '1', 'E', '7', 1, 8 FROM dual
      UNION ALL
      SELECT 136, '1', 'A', '1', 1, 5 FROM dual
      UNION ALL
      SELECT 136, '1', 'A', '2', 1, 6 FROM dual
      UNION ALL
      SELECT 136, '1', 'A', '3', 1, 7 FROM dual
      UNION ALL
      SELECT 136, '1', 'A', '4', 1, 8 FROM dual
      UNION ALL
      SELECT 136, '1', 'A', '5', 1, 8 FROM dual
      UNION ALL
      SELECT 136, '1', 'A', '6', 1, 8 FROM dual
      UNION ALL
      SELECT 136, '1', 'A', '7', 1, 8 FROM dual
      UNION ALL
      SELECT 136, '1', 'A', '8', 1, 8 FROM dual
      UNION ALL
      SELECT 136, '1', 'A', '9', 1, 8 FROM dual
      UNION ALL
      SELECT 136, '1', 'A', '10', 1, 8 FROM dual
      UNION ALL
      SELECT 136, '2', 'A', '1', 1, 10 FROM dual
      UNION ALL
      SELECT 136, '2', 'A', '2', 1, 10 FROM dual
      UNION ALL
      SELECT 136, '2', 'A', '3', 1, 10 FROM dual
      UNION ALL
      SELECT 136, '2', 'A', '4', 1, 11 FROM dual
      UNION ALL
      SELECT 136, '2', 'A', '5', 1, 10 FROM dual
      UNION ALL
      SELECT 136, '2', 'A', '6', 1, 10 FROM dual
      UNION ALL
      SELECT 136, '1', 'C', '1', 1, 5 FROM dual
      UNION ALL
      SELECT 136, '1', 'C', '2', 1, 6 FROM dual
      UNION ALL
      SELECT 136, '1', 'C', '3', 1, 7 FROM dual
      UNION ALL
      SELECT 136, '1', 'C', '4', 1, 8 FROM dual
      UNION ALL
      SELECT 136, '1', 'C', '5', 1, 8 FROM dual
      UNION ALL
      SELECT 136, '1', 'C', '6', 1, 8 FROM dual
      UNION ALL
      SELECT 136, '1', 'C', '7', 1, 8 FROM dual
      UNION ALL
      SELECT 136, '1', 'C', '8', 1, 8 FROM dual
      UNION ALL
      SELECT 136, '1', 'C', '9', 1, 8 FROM dual
      UNION ALL
      SELECT 136, '1', 'C', '10', 1, 8 FROM dual
      UNION ALL
      SELECT 136, '2', 'C', '1', 1, 10 FROM dual
      UNION ALL
      SELECT 136, '2', 'C', '2', 1, 10 FROM dual
      UNION ALL
      SELECT 136, '2', 'C', '3', 1, 10 FROM dual
      UNION ALL
      SELECT 136, '2', 'C', '4', 1, 11 FROM dual
      UNION ALL
      SELECT 136, '2', 'C', '5', 1, 10 FROM dual
      UNION ALL
      SELECT 136, '2', 'C', '6', 1, 10 FROM dual
      UNION ALL
      SELECT 136, '1', 'B', '1', 1, 13 FROM dual
      UNION ALL
      SELECT 136, '1', 'B', '2', 1, 14 FROM dual
      UNION ALL
      SELECT 136, '1', 'B', '3', 1, 15 FROM dual
      UNION ALL
      SELECT 136, '1', 'B', '4', 1, 16 FROM dual
      UNION ALL
      SELECT 136, '1', 'B', '5', 1, 17 FROM dual
      UNION ALL
      SELECT 136, '1', 'B', '6', 1, 18 FROM dual
      UNION ALL
      SELECT 136, '1', 'B', '7', 1, 19 FROM dual
      UNION ALL
      SELECT 136, '1', 'B', '8', 1, 20 FROM dual
      UNION ALL
      SELECT 136, '1', 'B', '9', 1, 21 FROM dual
      UNION ALL
      SELECT 136, '2', 'B', '1', 1, 11 FROM dual
      UNION ALL
      SELECT 136, '2', 'B', '2', 1, 11 FROM dual
      UNION ALL
      SELECT 136, '2', 'B', '3', 1, 12 FROM dual
      UNION ALL
      SELECT 136, '2', 'B', '4', 1, 12 FROM dual
      UNION ALL
      SELECT 136, '2', 'B', '5', 1, 13 FROM dual
      UNION ALL
      SELECT 136, '2', 'B', '6', 1, 14 FROM dual
      UNION ALL
      SELECT 136, '1', 'W', '1', 1, 6 FROM dual
  ) layout
  CROSS JOIN (SELECT LEVEL + (-1) AS x FROM dual CONNECT BY LEVEL <= 38) n WHERE n.x < layout.qty;

  INSERT INTO seat (venue_id, floor_label, section_name, row_label, seat_number)
  SELECT layout.vid, layout.fl, layout.zone_code, layout.row_code, CAST(layout.first_no + n.x AS VARCHAR2(40))
  FROM (
      SELECT 135 AS vid, '1' AS fl, '가' AS zone_code, '1' AS row_code, 1 AS first_no, 22 AS qty FROM dual
      UNION ALL
      SELECT 135, '1', '가', '2', 1, 26 FROM dual
      UNION ALL
      SELECT 135, '1', '가', '3', 1, 30 FROM dual
      UNION ALL
      SELECT 135, '1', '나', '1', 1, 9 FROM dual
      UNION ALL
      SELECT 135, '1', '나', '2', 1, 9 FROM dual
      UNION ALL
      SELECT 135, '1', '나', '3', 1, 10 FROM dual
      UNION ALL
      SELECT 135, '1', '나', '4', 1, 10 FROM dual
      UNION ALL
      SELECT 135, '1', '나', '5', 1, 10 FROM dual
      UNION ALL
      SELECT 135, '1', '나', '6', 1, 11 FROM dual
      UNION ALL
      SELECT 135, '1', '나', '7', 1, 12 FROM dual
      UNION ALL
      SELECT 135, '1', '나', '8', 1, 13 FROM dual
      UNION ALL
      SELECT 135, '1', '나', '9', 1, 7 FROM dual
      UNION ALL
      SELECT 135, '1', '나', '10', 1, 7 FROM dual
      UNION ALL
      SELECT 135, '1', '나', '11', 1, 8 FROM dual
      UNION ALL
      SELECT 135, '1', '다', '1', 1, 8 FROM dual
      UNION ALL
      SELECT 135, '1', '다', '2', 1, 9 FROM dual
      UNION ALL
      SELECT 135, '1', '다', '3', 1, 9 FROM dual
      UNION ALL
      SELECT 135, '1', '다', '4', 1, 11 FROM dual
      UNION ALL
      SELECT 135, '1', '다', '5', 1, 12 FROM dual
      UNION ALL
      SELECT 135, '1', '다', '6', 1, 13 FROM dual
      UNION ALL
      SELECT 135, '1', '다', '7', 1, 13 FROM dual
      UNION ALL
      SELECT 135, '1', '다', '8', 1, 4 FROM dual
      UNION ALL
      SELECT 135, '1', '라', '1', 1, 8 FROM dual
      UNION ALL
      SELECT 135, '1', '라', '2', 1, 9 FROM dual
      UNION ALL
      SELECT 135, '1', '라', '3', 1, 10 FROM dual
      UNION ALL
      SELECT 135, '1', '라', '4', 1, 11 FROM dual
      UNION ALL
      SELECT 135, '1', '라', '5', 1, 12 FROM dual
      UNION ALL
      SELECT 135, '1', '라', '6', 1, 13 FROM dual
      UNION ALL
      SELECT 135, '1', '라', '7', 1, 14 FROM dual
      UNION ALL
      SELECT 135, '1', '라', '8', 1, 4 FROM dual
      UNION ALL
      SELECT 135, '1', '마', '1', 1, 8 FROM dual
      UNION ALL
      SELECT 135, '1', '마', '2', 1, 9 FROM dual
      UNION ALL
      SELECT 135, '1', '마', '3', 1, 10 FROM dual
      UNION ALL
      SELECT 135, '1', '마', '4', 1, 10 FROM dual
      UNION ALL
      SELECT 135, '1', '마', '5', 1, 11 FROM dual
      UNION ALL
      SELECT 135, '1', '마', '6', 1, 12 FROM dual
      UNION ALL
      SELECT 135, '1', '마', '7', 1, 12 FROM dual
      UNION ALL
      SELECT 135, '1', '마', '8', 1, 13 FROM dual
      UNION ALL
      SELECT 135, '1', '마', '9', 1, 8 FROM dual
      UNION ALL
      SELECT 135, '1', '마', '10', 1, 8 FROM dual
      UNION ALL
      SELECT 135, '1', '마', '11', 1, 9 FROM dual
      UNION ALL
      SELECT 135, '1', 'W', '1', 1, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'O', '1', 1, 21 FROM dual
      UNION ALL
      SELECT 114, '1', 'O', '2', 22, 23 FROM dual
      UNION ALL
      SELECT 114, '1', 'O', '3', 45, 25 FROM dual
      UNION ALL
      SELECT 114, '1', 'O', '4', 70, 27 FROM dual
      UNION ALL
      SELECT 114, '1', 'O', '5', 97, 29 FROM dual
      UNION ALL
      SELECT 114, '1', 'A', '1', 1, 11 FROM dual
      UNION ALL
      SELECT 114, '1', 'A', '2', 12, 12 FROM dual
      UNION ALL
      SELECT 114, '1', 'A', '3', 24, 14 FROM dual
      UNION ALL
      SELECT 114, '1', 'A', '4', 38, 15 FROM dual
      UNION ALL
      SELECT 114, '1', 'A', '5', 53, 16 FROM dual
      UNION ALL
      SELECT 114, '1', 'A', '6', 69, 17 FROM dual
      UNION ALL
      SELECT 114, '1', 'A', '7', 86, 18 FROM dual
      UNION ALL
      SELECT 114, '1', 'C', '1', 1, 11 FROM dual
      UNION ALL
      SELECT 114, '1', 'C', '2', 12, 12 FROM dual
      UNION ALL
      SELECT 114, '1', 'C', '3', 24, 14 FROM dual
      UNION ALL
      SELECT 114, '1', 'C', '4', 38, 15 FROM dual
      UNION ALL
      SELECT 114, '1', 'C', '5', 53, 16 FROM dual
      UNION ALL
      SELECT 114, '1', 'C', '6', 69, 17 FROM dual
      UNION ALL
      SELECT 114, '1', 'C', '7', 86, 18 FROM dual
      UNION ALL
      SELECT 114, '1', 'B', '1', 1, 13 FROM dual
      UNION ALL
      SELECT 114, '1', 'B', '2', 14, 13 FROM dual
      UNION ALL
      SELECT 114, '1', 'B', '3', 27, 13 FROM dual
      UNION ALL
      SELECT 114, '1', 'B', '4', 40, 13 FROM dual
      UNION ALL
      SELECT 114, '1', 'B', '5', 53, 13 FROM dual
      UNION ALL
      SELECT 114, '1', 'B', '6', 66, 13 FROM dual
      UNION ALL
      SELECT 114, '1', 'B', '7', 79, 13 FROM dual
      UNION ALL
      SELECT 114, '1', 'D', '1', 1, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'D', '2', 10, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'D', '3', 19, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'D', '4', 28, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'D', '5', 37, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'D', '6', 46, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'D', '7', 55, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'D', '8', 64, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'D', '9', 73, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'D', '10', 82, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'D', '11', 91, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'D', '12', 100, 9 FROM dual
  ) layout
  CROSS JOIN (SELECT LEVEL + (-1) AS x FROM dual CONNECT BY LEVEL <= 38) n WHERE n.x < layout.qty;

  INSERT INTO seat (venue_id, floor_label, section_name, row_label, seat_number)
  SELECT layout.vid, layout.fl, layout.zone_code, layout.row_code, CAST(layout.first_no + n.x AS VARCHAR2(40))
  FROM (
      SELECT 114 AS vid, '1' AS fl, 'D' AS zone_code, '13' AS row_code, 109 AS first_no, 2 AS qty FROM dual
      UNION ALL
      SELECT 114, '1', 'H', '1', 1, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'H', '2', 10, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'H', '3', 19, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'H', '4', 28, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'H', '5', 37, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'H', '6', 46, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'H', '7', 55, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'H', '8', 64, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'H', '9', 73, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'H', '10', 82, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'H', '11', 91, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'H', '12', 100, 9 FROM dual
      UNION ALL
      SELECT 114, '1', 'H', '13', 109, 2 FROM dual
      UNION ALL
      SELECT 114, '1', 'E', '1', 1, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'E', '2', 11, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'E', '3', 21, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'E', '4', 31, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'E', '5', 41, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'E', '6', 51, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'E', '7', 61, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'E', '8', 71, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'E', '9', 81, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'E', '10', 91, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'E', '11', 101, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'E', '12', 111, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'E', '13', 121, 7 FROM dual
      UNION ALL
      SELECT 114, '1', 'G', '1', 1, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'G', '2', 11, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'G', '3', 21, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'G', '4', 31, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'G', '5', 41, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'G', '6', 51, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'G', '7', 61, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'G', '8', 71, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'G', '9', 81, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'G', '10', 91, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'G', '11', 101, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'G', '12', 111, 10 FROM dual
      UNION ALL
      SELECT 114, '1', 'G', '13', 121, 7 FROM dual
      UNION ALL
      SELECT 114, '1', 'F', '1', 1, 13 FROM dual
      UNION ALL
      SELECT 114, '1', 'F', '2', 14, 13 FROM dual
      UNION ALL
      SELECT 114, '1', 'F', '3', 27, 13 FROM dual
      UNION ALL
      SELECT 114, '1', 'F', '4', 40, 13 FROM dual
      UNION ALL
      SELECT 114, '1', 'F', '5', 53, 13 FROM dual
      UNION ALL
      SELECT 114, '1', 'F', '6', 66, 13 FROM dual
      UNION ALL
      SELECT 114, '1', 'F', '7', 79, 13 FROM dual
      UNION ALL
      SELECT 114, '1', 'F', '8', 92, 13 FROM dual
      UNION ALL
      SELECT 114, '1', 'F', '9', 105, 13 FROM dual
      UNION ALL
      SELECT 114, '1', 'F', '10', 118, 13 FROM dual
      UNION ALL
      SELECT 114, '1', 'F', '11', 131, 13 FROM dual
      UNION ALL
      SELECT 114, '2', 'A', '1', 1, 4 FROM dual
      UNION ALL
      SELECT 114, '2', 'A', '2', 5, 9 FROM dual
      UNION ALL
      SELECT 114, '2', 'A', '3', 14, 9 FROM dual
      UNION ALL
      SELECT 114, '2', 'A', '4', 23, 9 FROM dual
      UNION ALL
      SELECT 114, '2', 'A', '5', 32, 9 FROM dual
      UNION ALL
      SELECT 114, '2', 'A', '6', 41, 4 FROM dual
      UNION ALL
      SELECT 114, '2', 'E', '1', 1, 4 FROM dual
      UNION ALL
      SELECT 114, '2', 'E', '2', 5, 9 FROM dual
      UNION ALL
      SELECT 114, '2', 'E', '3', 14, 9 FROM dual
      UNION ALL
      SELECT 114, '2', 'E', '4', 23, 9 FROM dual
      UNION ALL
      SELECT 114, '2', 'E', '5', 32, 9 FROM dual
      UNION ALL
      SELECT 114, '2', 'E', '6', 41, 4 FROM dual
      UNION ALL
      SELECT 114, '2', 'B', '1', 1, 10 FROM dual
      UNION ALL
      SELECT 114, '2', 'B', '2', 11, 10 FROM dual
      UNION ALL
      SELECT 114, '2', 'B', '3', 21, 10 FROM dual
      UNION ALL
      SELECT 114, '2', 'B', '4', 31, 4 FROM dual
      UNION ALL
      SELECT 114, '2', 'B', '5', 35, 4 FROM dual
      UNION ALL
      SELECT 114, '2', 'D', '1', 1, 10 FROM dual
      UNION ALL
      SELECT 114, '2', 'D', '2', 11, 10 FROM dual
      UNION ALL
      SELECT 114, '2', 'D', '3', 21, 10 FROM dual
      UNION ALL
      SELECT 114, '2', 'D', '4', 31, 4 FROM dual
      UNION ALL
      SELECT 114, '2', 'D', '5', 35, 4 FROM dual
      UNION ALL
      SELECT 114, '2', 'C', '1', 1, 13 FROM dual
      UNION ALL
      SELECT 114, '2', 'C', '2', 14, 13 FROM dual
      UNION ALL
      SELECT 114, '2', 'C', '3', 27, 13 FROM dual
      UNION ALL
      SELECT 114, '2', 'C', '4', 40, 13 FROM dual
      UNION ALL
      SELECT 114, '2', 'C', '5', 53, 13 FROM dual
      UNION ALL
      SELECT 114, '3', 'A', '1', 1, 4 FROM dual
      UNION ALL
      SELECT 114, '3', 'A', '2', 5, 9 FROM dual
  ) layout
  CROSS JOIN (SELECT LEVEL + (-1) AS x FROM dual CONNECT BY LEVEL <= 38) n WHERE n.x < layout.qty;

  INSERT INTO seat (venue_id, floor_label, section_name, row_label, seat_number)
  SELECT layout.vid, layout.fl, layout.zone_code, layout.row_code, CAST(layout.first_no + n.x AS VARCHAR2(40))
  FROM (
      SELECT 114 AS vid, '3' AS fl, 'A' AS zone_code, '3' AS row_code, 14 AS first_no, 9 AS qty FROM dual
      UNION ALL
      SELECT 114, '3', 'A', '4', 23, 9 FROM dual
      UNION ALL
      SELECT 114, '3', 'A', '5', 32, 9 FROM dual
      UNION ALL
      SELECT 114, '3', 'A', '6', 41, 9 FROM dual
      UNION ALL
      SELECT 114, '3', 'A', '7', 50, 3 FROM dual
      UNION ALL
      SELECT 114, '3', 'E', '1', 1, 4 FROM dual
      UNION ALL
      SELECT 114, '3', 'E', '2', 5, 9 FROM dual
      UNION ALL
      SELECT 114, '3', 'E', '3', 14, 9 FROM dual
      UNION ALL
      SELECT 114, '3', 'E', '4', 23, 9 FROM dual
      UNION ALL
      SELECT 114, '3', 'E', '5', 32, 9 FROM dual
      UNION ALL
      SELECT 114, '3', 'E', '6', 41, 9 FROM dual
      UNION ALL
      SELECT 114, '3', 'E', '7', 50, 3 FROM dual
      UNION ALL
      SELECT 114, '3', 'B', '1', 1, 10 FROM dual
      UNION ALL
      SELECT 114, '3', 'B', '2', 11, 10 FROM dual
      UNION ALL
      SELECT 114, '3', 'B', '3', 21, 10 FROM dual
      UNION ALL
      SELECT 114, '3', 'B', '4', 31, 10 FROM dual
      UNION ALL
      SELECT 114, '3', 'B', '5', 41, 4 FROM dual
      UNION ALL
      SELECT 114, '3', 'B', '6', 45, 4 FROM dual
      UNION ALL
      SELECT 114, '3', 'D', '1', 1, 10 FROM dual
      UNION ALL
      SELECT 114, '3', 'D', '2', 11, 10 FROM dual
      UNION ALL
      SELECT 114, '3', 'D', '3', 21, 10 FROM dual
      UNION ALL
      SELECT 114, '3', 'D', '4', 31, 10 FROM dual
      UNION ALL
      SELECT 114, '3', 'D', '5', 41, 4 FROM dual
      UNION ALL
      SELECT 114, '3', 'D', '6', 45, 4 FROM dual
      UNION ALL
      SELECT 114, '3', 'C', '1', 1, 13 FROM dual
      UNION ALL
      SELECT 114, '3', 'C', '2', 14, 13 FROM dual
      UNION ALL
      SELECT 114, '3', 'C', '3', 27, 13 FROM dual
      UNION ALL
      SELECT 114, '3', 'C', '4', 40, 13 FROM dual
      UNION ALL
      SELECT 114, '3', 'C', '5', 53, 13 FROM dual
      UNION ALL
      SELECT 114, '3', 'C', '6', 66, 13 FROM dual
      UNION ALL
      SELECT 134, '1', 'O', '1', 1, 16 FROM dual
      UNION ALL
      SELECT 134, '1', 'O', '2', 17, 16 FROM dual
      UNION ALL
      SELECT 134, '1', 'O', '3', 33, 16 FROM dual
      UNION ALL
      SELECT 134, '1', 'O', '4', 49, 16 FROM dual
      UNION ALL
      SELECT 134, '1', 'O', '5', 65, 16 FROM dual
      UNION ALL
      SELECT 134, '1', 'O', '6', 81, 14 FROM dual
      UNION ALL
      SELECT 134, '1', 'O', '7', 95, 12 FROM dual
      UNION ALL
      SELECT 134, '1', 'O', '8', 107, 6 FROM dual
      UNION ALL
      SELECT 134, '1', 'A', '1', 1, 6 FROM dual
      UNION ALL
      SELECT 134, '1', 'A', '2', 7, 9 FROM dual
      UNION ALL
      SELECT 134, '1', 'A', '3', 16, 11 FROM dual
      UNION ALL
      SELECT 134, '1', 'A', '4', 27, 8 FROM dual
      UNION ALL
      SELECT 134, '1', 'A', '5', 35, 2 FROM dual
      UNION ALL
      SELECT 134, '1', 'E', '1', 1, 6 FROM dual
      UNION ALL
      SELECT 134, '1', 'E', '2', 7, 9 FROM dual
      UNION ALL
      SELECT 134, '1', 'E', '3', 16, 11 FROM dual
      UNION ALL
      SELECT 134, '1', 'E', '4', 27, 8 FROM dual
      UNION ALL
      SELECT 134, '1', 'E', '5', 35, 2 FROM dual
      UNION ALL
      SELECT 134, '1', 'B', '1', 1, 11 FROM dual
      UNION ALL
      SELECT 134, '1', 'B', '2', 12, 11 FROM dual
      UNION ALL
      SELECT 134, '1', 'B', '3', 23, 11 FROM dual
      UNION ALL
      SELECT 134, '1', 'B', '4', 34, 11 FROM dual
      UNION ALL
      SELECT 134, '1', 'B', '5', 45, 12 FROM dual
      UNION ALL
      SELECT 134, '1', 'B', '6', 57, 13 FROM dual
      UNION ALL
      SELECT 134, '1', 'B', '7', 70, 14 FROM dual
      UNION ALL
      SELECT 134, '1', 'B', '8', 84, 15 FROM dual
      UNION ALL
      SELECT 134, '1', 'B', '9', 99, 12 FROM dual
      UNION ALL
      SELECT 134, '1', 'B', '10', 111, 2 FROM dual
      UNION ALL
      SELECT 134, '1', 'D', '1', 1, 11 FROM dual
      UNION ALL
      SELECT 134, '1', 'D', '2', 12, 11 FROM dual
      UNION ALL
      SELECT 134, '1', 'D', '3', 23, 11 FROM dual
      UNION ALL
      SELECT 134, '1', 'D', '4', 34, 11 FROM dual
      UNION ALL
      SELECT 134, '1', 'D', '5', 45, 12 FROM dual
      UNION ALL
      SELECT 134, '1', 'D', '6', 57, 13 FROM dual
      UNION ALL
      SELECT 134, '1', 'D', '7', 70, 14 FROM dual
      UNION ALL
      SELECT 134, '1', 'D', '8', 84, 15 FROM dual
      UNION ALL
      SELECT 134, '1', 'D', '9', 99, 12 FROM dual
      UNION ALL
      SELECT 134, '1', 'D', '10', 111, 2 FROM dual
      UNION ALL
      SELECT 134, '1', 'C', '1', 1, 8 FROM dual
      UNION ALL
      SELECT 134, '1', 'C', '2', 9, 9 FROM dual
      UNION ALL
      SELECT 134, '1', 'C', '3', 18, 10 FROM dual
      UNION ALL
      SELECT 134, '1', 'C', '4', 28, 11 FROM dual
      UNION ALL
      SELECT 134, '1', 'C', '5', 39, 12 FROM dual
      UNION ALL
      SELECT 134, '1', 'C', '6', 51, 13 FROM dual
      UNION ALL
      SELECT 134, '1', 'C', '7', 64, 14 FROM dual
      UNION ALL
      SELECT 134, '1', 'C', '8', 78, 15 FROM dual
      UNION ALL
      SELECT 134, '1', 'C', '9', 93, 4 FROM dual
      UNION ALL
      SELECT 134, '2', 'A', '1', 1, 8 FROM dual
      UNION ALL
      SELECT 134, '2', 'A', '2', 9, 8 FROM dual
      UNION ALL
      SELECT 134, '2', 'B', '1', 1, 8 FROM dual
  ) layout
  CROSS JOIN (SELECT LEVEL + (-1) AS x FROM dual CONNECT BY LEVEL <= 38) n WHERE n.x < layout.qty;

  INSERT INTO seat (venue_id, floor_label, section_name, row_label, seat_number)
  SELECT layout.vid, layout.fl, layout.zone_code, layout.row_code, CAST(layout.first_no + n.x AS VARCHAR2(40))
  FROM (
      SELECT 134 AS vid, '2' AS fl, 'B' AS zone_code, '2' AS row_code, 9 AS first_no, 9 AS qty FROM dual
      UNION ALL
      SELECT 134, '2', 'C', '1', 1, 10 FROM dual
      UNION ALL
      SELECT 134, '2', 'C', '2', 11, 11 FROM dual
      UNION ALL
      SELECT 134, '2', 'D', '1', 1, 7 FROM dual
      UNION ALL
      SELECT 134, '2', 'D', '2', 8, 8 FROM dual
      UNION ALL
      SELECT 134, '2', 'E', '1', 1, 7 FROM dual
      UNION ALL
      SELECT 134, '2', 'E', '2', 8, 8 FROM dual
      UNION ALL
      SELECT 134, '2', 'F', '1', 1, 10 FROM dual
      UNION ALL
      SELECT 134, '2', 'F', '2', 11, 11 FROM dual
      UNION ALL
      SELECT 134, '2', 'G', '1', 1, 8 FROM dual
      UNION ALL
      SELECT 134, '2', 'G', '2', 9, 9 FROM dual
      UNION ALL
      SELECT 134, '2', 'H', '1', 1, 8 FROM dual
      UNION ALL
      SELECT 134, '2', 'H', '2', 9, 9 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'A', 5, 11 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'A', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'A', 32, 11 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'B', 4, 12 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'B', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'B', 32, 12 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'C', 3, 13 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'C', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'C', 32, 13 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'D', 2, 14 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'D', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'D', 32, 14 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'E', 3, 13 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'E', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'E', 32, 13 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'F', 3, 13 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'F', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'F', 32, 13 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'G', 3, 13 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'G', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'G', 32, 13 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'H', 3, 13 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'H', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'H', 32, 13 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'I', 3, 13 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'I', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'I', 32, 13 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'J', 2, 14 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'J', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'J', 32, 14 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'K', 2, 14 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'K', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'K', 32, 14 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'L', 2, 14 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'L', 16, 10 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'L', 32, 14 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'M', 2, 14 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'M', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'M', 32, 14 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'N', 2, 14 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'N', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'N', 32, 14 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'O', 1, 15 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'O', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'O', 32, 15 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'P', 1, 15 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'P', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'P', 32, 15 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'Q', 1, 15 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'Q', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'Q', 32, 15 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'R', 1, 15 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'R', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'R', 32, 15 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'S', 1, 15 FROM dual
      UNION ALL
      SELECT 113, '1', '중앙', 'S', 16, 16 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'S', 32, 15 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'T', 1, 15 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'T', 32, 15 FROM dual
      UNION ALL
      SELECT 113, '1', '좌측', 'U', 3, 13 FROM dual
      UNION ALL
      SELECT 113, '1', '우측', 'U', 32, 13 FROM dual
      UNION ALL
      SELECT 113, '2', '좌측', 'A', 1, 5 FROM dual
      UNION ALL
      SELECT 113, '2', '우측', 'A', 46, 5 FROM dual
      UNION ALL
      SELECT 113, '2', '좌측', 'B', 1, 5 FROM dual
      UNION ALL
      SELECT 113, '2', '우측', 'B', 46, 5 FROM dual
      UNION ALL
      SELECT 113, '2', '좌측', 'C', 1, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '우측', 'C', 41, 10 FROM dual
  ) layout
  CROSS JOIN (SELECT LEVEL + (-1) AS x FROM dual CONNECT BY LEVEL <= 38) n WHERE n.x < layout.qty;

  INSERT INTO seat (venue_id, floor_label, section_name, row_label, seat_number)
  SELECT layout.vid, layout.fl, layout.zone_code, layout.row_code, CAST(layout.first_no + n.x AS VARCHAR2(40))
  FROM (
      SELECT 113 AS vid, '2' AS fl, '좌중앙' AS zone_code, 'C' AS row_code, 11 AS first_no, 10 AS qty FROM dual
      UNION ALL
      SELECT 113, '2', '우중앙', 'C', 31, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '중앙', 'C', 21, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '좌측', 'D', 1, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '우측', 'D', 41, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '좌중앙', 'D', 11, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '우중앙', 'D', 31, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '중앙', 'D', 21, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '좌측', 'E', 1, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '우측', 'E', 41, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '좌중앙', 'E', 11, 4 FROM dual
      UNION ALL
      SELECT 113, '2', '우중앙', 'E', 37, 4 FROM dual
      UNION ALL
      SELECT 113, '2', '중앙', 'E', 21, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '좌측', 'F', 1, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '우측', 'F', 41, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '좌중앙', 'F', 11, 4 FROM dual
      UNION ALL
      SELECT 113, '2', '우중앙', 'F', 37, 4 FROM dual
      UNION ALL
      SELECT 113, '2', '중앙', 'F', 21, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '좌측', 'G', 1, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '우측', 'G', 41, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '좌중앙', 'G', 11, 4 FROM dual
      UNION ALL
      SELECT 113, '2', '우중앙', 'G', 37, 4 FROM dual
      UNION ALL
      SELECT 113, '2', '중앙', 'G', 21, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '좌측', 'H', 2, 9 FROM dual
      UNION ALL
      SELECT 113, '2', '우측', 'H', 41, 9 FROM dual
      UNION ALL
      SELECT 113, '2', '좌중앙', 'H', 11, 4 FROM dual
      UNION ALL
      SELECT 113, '2', '우중앙', 'H', 37, 4 FROM dual
      UNION ALL
      SELECT 113, '2', '중앙', 'H', 21, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '좌측', 'I', 3, 8 FROM dual
      UNION ALL
      SELECT 113, '2', '우측', 'I', 41, 8 FROM dual
      UNION ALL
      SELECT 113, '2', '좌중앙', 'I', 11, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '우중앙', 'I', 31, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '중앙', 'I', 21, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '좌측', 'J', 5, 6 FROM dual
      UNION ALL
      SELECT 113, '2', '우측', 'J', 41, 6 FROM dual
      UNION ALL
      SELECT 113, '2', '좌중앙', 'J', 11, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '우중앙', 'J', 31, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '중앙', 'J', 21, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '좌측', 'K', 6, 5 FROM dual
      UNION ALL
      SELECT 113, '2', '우측', 'K', 41, 5 FROM dual
      UNION ALL
      SELECT 113, '2', '좌중앙', 'K', 11, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '우중앙', 'K', 31, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '중앙', 'K', 21, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '좌측', 'L', 7, 4 FROM dual
      UNION ALL
      SELECT 113, '2', '우측', 'L', 41, 4 FROM dual
      UNION ALL
      SELECT 113, '2', '좌중앙', 'L', 11, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '우중앙', 'L', 31, 10 FROM dual
      UNION ALL
      SELECT 113, '2', '중앙', 'L', 21, 10 FROM dual
      UNION ALL
      SELECT 133, '1', '좌측', 'A', 8, 8 FROM dual
      UNION ALL
      SELECT 133, '1', '중앙', 'A', 21, 9 FROM dual
      UNION ALL
      SELECT 133, '1', '우측', 'A', 35, 8 FROM dual
      UNION ALL
      SELECT 133, '1', '좌측', 'B', 7, 9 FROM dual
      UNION ALL
      SELECT 133, '1', '중앙', 'B', 20, 10 FROM dual
      UNION ALL
      SELECT 133, '1', '우측', 'B', 35, 9 FROM dual
      UNION ALL
      SELECT 133, '1', '좌측', 'C', 7, 9 FROM dual
      UNION ALL
      SELECT 133, '1', '중앙', 'C', 20, 11 FROM dual
      UNION ALL
      SELECT 133, '1', '우측', 'C', 35, 9 FROM dual
      UNION ALL
      SELECT 133, '1', '좌측', 'D', 6, 10 FROM dual
      UNION ALL
      SELECT 133, '1', '중앙', 'D', 19, 12 FROM dual
      UNION ALL
      SELECT 133, '1', '우측', 'D', 35, 10 FROM dual
      UNION ALL
      SELECT 133, '1', '좌측', 'E', 5, 11 FROM dual
      UNION ALL
      SELECT 133, '1', '중앙', 'E', 19, 13 FROM dual
      UNION ALL
      SELECT 133, '1', '우측', 'E', 35, 11 FROM dual
      UNION ALL
      SELECT 133, '1', '좌측', 'F', 4, 12 FROM dual
      UNION ALL
      SELECT 133, '1', '중앙', 'F', 18, 14 FROM dual
      UNION ALL
      SELECT 133, '1', '우측', 'F', 35, 12 FROM dual
      UNION ALL
      SELECT 133, '1', '좌측', 'G', 4, 12 FROM dual
      UNION ALL
      SELECT 133, '1', '중앙', 'G', 18, 15 FROM dual
      UNION ALL
      SELECT 133, '1', '우측', 'G', 35, 12 FROM dual
      UNION ALL
      SELECT 133, '1', '좌측', 'H', 4, 12 FROM dual
      UNION ALL
      SELECT 133, '1', '중앙', 'H', 17, 16 FROM dual
      UNION ALL
      SELECT 133, '1', '우측', 'H', 35, 12 FROM dual
      UNION ALL
      SELECT 133, '1', '좌측', 'I', 3, 13 FROM dual
      UNION ALL
      SELECT 133, '1', '중앙', 'I', 17, 17 FROM dual
      UNION ALL
      SELECT 133, '1', '우측', 'I', 35, 13 FROM dual
      UNION ALL
      SELECT 133, '1', '좌측', 'J', 2, 14 FROM dual
      UNION ALL
      SELECT 133, '1', '중앙', 'J', 16, 18 FROM dual
      UNION ALL
      SELECT 133, '1', '우측', 'J', 35, 14 FROM dual
      UNION ALL
      SELECT 133, '1', '좌측', 'K', 1, 15 FROM dual
      UNION ALL
      SELECT 133, '1', '중앙', 'K', 16, 19 FROM dual
  ) layout
  CROSS JOIN (SELECT LEVEL + (-1) AS x FROM dual CONNECT BY LEVEL <= 38) n WHERE n.x < layout.qty;

  INSERT INTO seat (venue_id, floor_label, section_name, row_label, seat_number)
  SELECT layout.vid, layout.fl, layout.zone_code, layout.row_code, CAST(layout.first_no + n.x AS VARCHAR2(40))
  FROM (
      SELECT 133 AS vid, '1' AS fl, '우측' AS zone_code, 'K' AS row_code, 35 AS first_no, 14 AS qty FROM dual
      UNION ALL
      SELECT 133, '1', '좌측', 'L', 6, 10 FROM dual
      UNION ALL
      SELECT 133, '1', '중앙', 'L', 30, 5 FROM dual
      UNION ALL
      SELECT 133, '1', '우측', 'L', 35, 8 FROM dual
      UNION ALL
      SELECT 133, '1', '좌측', 'M', 6, 10 FROM dual
      UNION ALL
      SELECT 133, '1', '중앙', 'M', 28, 7 FROM dual
      UNION ALL
      SELECT 133, '1', '우측', 'M', 35, 12 FROM dual
      UNION ALL
      SELECT 133, '1', '좌측', 'N', 5, 11 FROM dual
      UNION ALL
      SELECT 133, '1', '중앙', 'N', 28, 7 FROM dual
      UNION ALL
      SELECT 133, '1', '우측', 'N', 35, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '1', 1, 5 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '2', 6, 6 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '3', 12, 7 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '4', 19, 8 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '5', 27, 9 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '6', 36, 10 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '7', 46, 11 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '8', 57, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '9', 69, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '10', 82, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '11', 95, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '12', 108, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '13', 121, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '14', 134, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '15', 147, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '16', 160, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '17', 173, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'A', '18', 186, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '1', 1, 5 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '2', 6, 6 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '3', 12, 7 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '4', 19, 8 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '5', 27, 9 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '6', 36, 10 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '7', 46, 11 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '8', 57, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '9', 69, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '10', 82, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '11', 95, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '12', 108, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '13', 121, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '14', 134, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '15', 147, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '16', 160, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '17', 173, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '18', 186, 13 FROM dual
      UNION ALL
      SELECT 110, '1', 'E', '19', 199, 2 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '1', 1, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '2', 13, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '3', 25, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '4', 37, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '5', 49, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '6', 61, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '7', 73, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '8', 85, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '9', 97, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '10', 109, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '11', 121, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '12', 133, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '13', 145, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '14', 157, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '15', 169, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '16', 181, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '17', 193, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '18', 205, 10 FROM dual
      UNION ALL
      SELECT 110, '1', 'B', '19', 215, 5 FROM dual
      UNION ALL
      SELECT 110, '1', 'C', '1', 1, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'C', '2', 13, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'C', '3', 25, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'C', '4', 37, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'C', '5', 49, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'C', '6', 61, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'C', '7', 73, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'C', '8', 85, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'C', '9', 97, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'C', '10', 109, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'C', '11', 121, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'C', '12', 133, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'C', '13', 145, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'C', '14', 157, 12 FROM dual
  ) layout
  CROSS JOIN (SELECT LEVEL + (-1) AS x FROM dual CONNECT BY LEVEL <= 38) n WHERE n.x < layout.qty;

  INSERT INTO seat (venue_id, floor_label, section_name, row_label, seat_number)
  SELECT layout.vid, layout.fl, layout.zone_code, layout.row_code, CAST(layout.first_no + n.x AS VARCHAR2(40))
  FROM (
      SELECT 110 AS vid, '1' AS fl, 'C' AS zone_code, '15' AS row_code, 169 AS first_no, 12 AS qty FROM dual
      UNION ALL
      SELECT 110, '1', 'C', '16', 181, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '1', 1, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '2', 13, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '3', 25, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '4', 37, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '5', 49, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '6', 61, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '7', 73, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '8', 85, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '9', 97, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '10', 109, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '11', 121, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '12', 133, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '13', 145, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '14', 157, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '15', 169, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '16', 181, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '17', 193, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '18', 205, 12 FROM dual
      UNION ALL
      SELECT 110, '1', 'D', '19', 217, 5 FROM dual
      UNION ALL
      SELECT 110, '2', 'A', '1', 1, 4 FROM dual
      UNION ALL
      SELECT 110, '2', 'A', '2', 5, 5 FROM dual
      UNION ALL
      SELECT 110, '2', 'A', '3', 10, 4 FROM dual
      UNION ALL
      SELECT 110, '2', 'A', '4', 14, 4 FROM dual
      UNION ALL
      SELECT 110, '2', 'A', '5', 18, 5 FROM dual
      UNION ALL
      SELECT 110, '2', 'A', '6', 23, 5 FROM dual
      UNION ALL
      SELECT 110, '2', 'A', '7', 28, 6 FROM dual
      UNION ALL
      SELECT 110, '2', 'A', '13', 34, 7 FROM dual
      UNION ALL
      SELECT 110, '2', 'A', '14', 41, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'A', '15', 49, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'A', '16', 57, 9 FROM dual
      UNION ALL
      SELECT 110, '2', 'A', '17', 66, 9 FROM dual
      UNION ALL
      SELECT 110, '2', 'A', '18', 75, 9 FROM dual
      UNION ALL
      SELECT 110, '2', 'A', '19', 84, 5 FROM dual
      UNION ALL
      SELECT 110, '2', 'G', '1', 1, 4 FROM dual
      UNION ALL
      SELECT 110, '2', 'G', '2', 5, 5 FROM dual
      UNION ALL
      SELECT 110, '2', 'G', '3', 10, 4 FROM dual
      UNION ALL
      SELECT 110, '2', 'G', '4', 14, 4 FROM dual
      UNION ALL
      SELECT 110, '2', 'G', '5', 18, 5 FROM dual
      UNION ALL
      SELECT 110, '2', 'G', '6', 23, 5 FROM dual
      UNION ALL
      SELECT 110, '2', 'G', '7', 28, 6 FROM dual
      UNION ALL
      SELECT 110, '2', 'G', '13', 34, 7 FROM dual
      UNION ALL
      SELECT 110, '2', 'G', '14', 41, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'G', '15', 49, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'G', '16', 57, 9 FROM dual
      UNION ALL
      SELECT 110, '2', 'G', '17', 66, 9 FROM dual
      UNION ALL
      SELECT 110, '2', 'G', '18', 75, 9 FROM dual
      UNION ALL
      SELECT 110, '2', 'G', '19', 84, 5 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '1', 1, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '2', 9, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '3', 17, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '4', 25, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '5', 33, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '6', 41, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '7', 49, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '8', 57, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '9', 65, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '10', 73, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '11', 81, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '12', 89, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '13', 97, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '14', 105, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '15', 113, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '16', 121, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '17', 129, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'B', '18', 137, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'F', '1', 1, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'F', '2', 9, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'F', '3', 17, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'F', '4', 25, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'F', '5', 33, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'F', '6', 41, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'F', '7', 49, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'F', '8', 57, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'F', '9', 65, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'F', '10', 73, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'F', '11', 81, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'F', '12', 89, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'F', '13', 97, 8 FROM dual
  ) layout
  CROSS JOIN (SELECT LEVEL + (-1) AS x FROM dual CONNECT BY LEVEL <= 38) n WHERE n.x < layout.qty;

  INSERT INTO seat (venue_id, floor_label, section_name, row_label, seat_number)
  SELECT layout.vid, layout.fl, layout.zone_code, layout.row_code, CAST(layout.first_no + n.x AS VARCHAR2(40))
  FROM (
      SELECT 110 AS vid, '2' AS fl, 'F' AS zone_code, '14' AS row_code, 105 AS first_no, 8 AS qty FROM dual
      UNION ALL
      SELECT 110, '2', 'F', '15', 113, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'F', '16', 121, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'F', '17', 129, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'F', '18', 137, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '1', 1, 13 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '2', 14, 13 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '3', 27, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '4', 35, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '5', 43, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '6', 51, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '7', 59, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '8', 67, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '9', 75, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '10', 83, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '11', 91, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '12', 99, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '13', 107, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '14', 115, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '15', 123, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '16', 131, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '17', 139, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'C', '18', 147, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '1', 1, 13 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '2', 14, 13 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '3', 27, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '4', 35, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '5', 43, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '6', 51, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '7', 59, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '8', 67, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '9', 75, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '10', 83, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '11', 91, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '12', 99, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '13', 107, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '14', 115, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '15', 123, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '16', 131, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '17', 139, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'E', '18', 147, 8 FROM dual
      UNION ALL
      SELECT 110, '2', 'D', '1', 1, 10 FROM dual
      UNION ALL
      SELECT 110, '2', 'D', '2', 11, 10 FROM dual
      UNION ALL
      SELECT 110, '2', 'D', '3', 21, 10 FROM dual
      UNION ALL
      SELECT 110, '2', 'D', '4', 31, 10 FROM dual
      UNION ALL
      SELECT 110, '2', 'D', '5', 41, 10 FROM dual
      UNION ALL
      SELECT 110, '2', 'D', '6', 51, 16 FROM dual
      UNION ALL
      SELECT 110, '2', 'D', '7', 67, 20 FROM dual
      UNION ALL
      SELECT 110, '2', 'D', '8', 87, 18 FROM dual
      UNION ALL
      SELECT 110, '2', 'D', '9', 105, 18 FROM dual
      UNION ALL
      SELECT 110, '2', 'D', '10', 123, 18 FROM dual
      UNION ALL
      SELECT 110, '2', 'D', '11', 141, 18 FROM dual
      UNION ALL
      SELECT 110, '2', 'D', '12', 159, 20 FROM dual
      UNION ALL
      SELECT 110, '2', 'D', '13', 179, 4 FROM dual
      UNION ALL
      SELECT 110, '2', 'D', '14', 183, 4 FROM dual
      UNION ALL
      SELECT 110, '2', 'D', '15', 187, 2 FROM dual
      UNION ALL
      SELECT 110, '2', 'D', '16', 189, 2 FROM dual
      UNION ALL
      SELECT 110, '2', 'D', '17', 191, 2 FROM dual
      UNION ALL
      SELECT 110, '3', 'A', '1', 1, 7 FROM dual
      UNION ALL
      SELECT 110, '3', 'A', '2', 8, 7 FROM dual
      UNION ALL
      SELECT 110, '3', 'A', '3', 15, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'A', '4', 23, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'A', '5', 31, 9 FROM dual
      UNION ALL
      SELECT 110, '3', 'A', '6', 40, 9 FROM dual
      UNION ALL
      SELECT 110, '3', 'A', '7', 49, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'A', '8', 59, 3 FROM dual
      UNION ALL
      SELECT 110, '3', 'A', '9', 62, 3 FROM dual
      UNION ALL
      SELECT 110, '3', 'A', '10', 65, 3 FROM dual
      UNION ALL
      SELECT 110, '3', 'A', '11', 68, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'A', '12', 78, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'A', '13', 88, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'A', '14', 98, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'A', '15', 108, 4 FROM dual
      UNION ALL
      SELECT 110, '3', 'A', '16', 112, 4 FROM dual
      UNION ALL
      SELECT 110, '3', 'A', '17', 116, 4 FROM dual
      UNION ALL
      SELECT 110, '3', 'H', '1', 1, 7 FROM dual
      UNION ALL
      SELECT 110, '3', 'H', '2', 8, 7 FROM dual
      UNION ALL
      SELECT 110, '3', 'H', '3', 15, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'H', '4', 23, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'H', '5', 31, 9 FROM dual
  ) layout
  CROSS JOIN (SELECT LEVEL + (-1) AS x FROM dual CONNECT BY LEVEL <= 38) n WHERE n.x < layout.qty;

  INSERT INTO seat (venue_id, floor_label, section_name, row_label, seat_number)
  SELECT layout.vid, layout.fl, layout.zone_code, layout.row_code, CAST(layout.first_no + n.x AS VARCHAR2(40))
  FROM (
      SELECT 110 AS vid, '3' AS fl, 'H' AS zone_code, '6' AS row_code, 40 AS first_no, 9 AS qty FROM dual
      UNION ALL
      SELECT 110, '3', 'H', '7', 49, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'H', '8', 59, 3 FROM dual
      UNION ALL
      SELECT 110, '3', 'H', '9', 62, 3 FROM dual
      UNION ALL
      SELECT 110, '3', 'H', '10', 65, 3 FROM dual
      UNION ALL
      SELECT 110, '3', 'H', '11', 68, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'H', '12', 78, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'H', '13', 88, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'H', '14', 98, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'H', '15', 108, 4 FROM dual
      UNION ALL
      SELECT 110, '3', 'H', '16', 112, 4 FROM dual
      UNION ALL
      SELECT 110, '3', 'H', '17', 116, 4 FROM dual
      UNION ALL
      SELECT 110, '3', 'B', '1', 1, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'B', '2', 9, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'B', '3', 17, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'B', '4', 25, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'B', '5', 33, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'B', '6', 41, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'B', '7', 49, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'B', '8', 57, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'B', '9', 65, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'B', '10', 73, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'B', '11', 81, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'B', '12', 89, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'B', '13', 97, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'B', '14', 105, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'B', '15', 113, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'B', '16', 121, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'B', '17', 129, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'G', '1', 1, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'G', '2', 9, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'G', '3', 17, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'G', '4', 25, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'G', '5', 33, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'G', '6', 41, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'G', '7', 49, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'G', '8', 57, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'G', '9', 65, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'G', '10', 73, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'G', '11', 81, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'G', '12', 89, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'G', '13', 97, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'G', '14', 105, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'G', '15', 113, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'G', '16', 121, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'G', '17', 129, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'C', '1', 1, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'C', '2', 9, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'C', '3', 17, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'C', '4', 25, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'C', '5', 33, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'C', '6', 41, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'C', '7', 49, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'C', '8', 57, 2 FROM dual
      UNION ALL
      SELECT 110, '3', 'C', '9', 59, 2 FROM dual
      UNION ALL
      SELECT 110, '3', 'C', '10', 61, 2 FROM dual
      UNION ALL
      SELECT 110, '3', 'C', '11', 63, 7 FROM dual
      UNION ALL
      SELECT 110, '3', 'C', '12', 70, 7 FROM dual
      UNION ALL
      SELECT 110, '3', 'C', '13', 77, 7 FROM dual
      UNION ALL
      SELECT 110, '3', 'C', '14', 84, 7 FROM dual
      UNION ALL
      SELECT 110, '3', 'C', '15', 91, 2 FROM dual
      UNION ALL
      SELECT 110, '3', 'C', '16', 93, 2 FROM dual
      UNION ALL
      SELECT 110, '3', 'C', '17', 95, 2 FROM dual
      UNION ALL
      SELECT 110, '3', 'F', '1', 1, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'F', '2', 9, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'F', '3', 17, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'F', '4', 25, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'F', '5', 33, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'F', '6', 41, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'F', '7', 49, 8 FROM dual
      UNION ALL
      SELECT 110, '3', 'F', '8', 57, 2 FROM dual
      UNION ALL
      SELECT 110, '3', 'F', '9', 59, 2 FROM dual
      UNION ALL
      SELECT 110, '3', 'F', '10', 61, 2 FROM dual
      UNION ALL
      SELECT 110, '3', 'F', '11', 63, 7 FROM dual
      UNION ALL
      SELECT 110, '3', 'F', '12', 70, 7 FROM dual
      UNION ALL
      SELECT 110, '3', 'F', '13', 77, 7 FROM dual
      UNION ALL
      SELECT 110, '3', 'F', '14', 84, 7 FROM dual
      UNION ALL
      SELECT 110, '3', 'F', '15', 91, 2 FROM dual
      UNION ALL
      SELECT 110, '3', 'F', '16', 93, 2 FROM dual
      UNION ALL
      SELECT 110, '3', 'F', '17', 95, 2 FROM dual
  ) layout
  CROSS JOIN (SELECT LEVEL + (-1) AS x FROM dual CONNECT BY LEVEL <= 38) n WHERE n.x < layout.qty;

  INSERT INTO seat (venue_id, floor_label, section_name, row_label, seat_number)
  SELECT layout.vid, layout.fl, layout.zone_code, layout.row_code, CAST(layout.first_no + n.x AS VARCHAR2(40))
  FROM (
      SELECT 110 AS vid, '3' AS fl, 'D' AS zone_code, '1' AS row_code, 1 AS first_no, 9 AS qty FROM dual
      UNION ALL
      SELECT 110, '3', 'D', '2', 10, 9 FROM dual
      UNION ALL
      SELECT 110, '3', 'D', '3', 19, 9 FROM dual
      UNION ALL
      SELECT 110, '3', 'D', '4', 28, 9 FROM dual
      UNION ALL
      SELECT 110, '3', 'D', '5', 37, 9 FROM dual
      UNION ALL
      SELECT 110, '3', 'D', '6', 46, 9 FROM dual
      UNION ALL
      SELECT 110, '3', 'D', '7', 55, 9 FROM dual
      UNION ALL
      SELECT 110, '3', 'D', '8', 64, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'D', '9', 74, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'D', '10', 84, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'D', '11', 94, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'D', '12', 104, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'D', '13', 114, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'D', '14', 124, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'D', '15', 134, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'D', '16', 144, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'D', '17', 154, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'E', '1', 1, 9 FROM dual
      UNION ALL
      SELECT 110, '3', 'E', '2', 10, 9 FROM dual
      UNION ALL
      SELECT 110, '3', 'E', '3', 19, 9 FROM dual
      UNION ALL
      SELECT 110, '3', 'E', '4', 28, 9 FROM dual
      UNION ALL
      SELECT 110, '3', 'E', '5', 37, 9 FROM dual
      UNION ALL
      SELECT 110, '3', 'E', '6', 46, 9 FROM dual
      UNION ALL
      SELECT 110, '3', 'E', '7', 55, 9 FROM dual
      UNION ALL
      SELECT 110, '3', 'E', '8', 64, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'E', '9', 74, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'E', '10', 84, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'E', '11', 94, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'E', '12', 104, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'E', '13', 114, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'E', '14', 124, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'E', '15', 134, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'E', '16', 144, 10 FROM dual
      UNION ALL
      SELECT 110, '3', 'E', '17', 154, 10 FROM dual
      UNION ALL
      SELECT 130, '2', 'B', '1', 1, 21 FROM dual
      UNION ALL
      SELECT 130, '2', 'B', '2', 1, 25 FROM dual
      UNION ALL
      SELECT 130, '2', 'B', '3', 1, 29 FROM dual
      UNION ALL
      SELECT 130, '2', 'B', '4', 1, 29 FROM dual
      UNION ALL
      SELECT 130, '2', 'B', '5', 1, 29 FROM dual
      UNION ALL
      SELECT 130, '2', 'B', '6', 1, 29 FROM dual
      UNION ALL
      SELECT 130, '2', 'B', '7', 1, 29 FROM dual
      UNION ALL
      SELECT 130, '2', 'B', '8', 1, 29 FROM dual
      UNION ALL
      SELECT 130, '2', 'B', '9', 1, 29 FROM dual
      UNION ALL
      SELECT 130, '2', 'B', '10', 1, 23 FROM dual
      UNION ALL
      SELECT 130, '2', 'B', '11', 1, 12 FROM dual
      UNION ALL
      SELECT 140, '1', 'A', '1', 1, 21 FROM dual
      UNION ALL
      SELECT 140, '1', 'A', '2', 1, 23 FROM dual
      UNION ALL
      SELECT 140, '1', 'A', '3', 1, 24 FROM dual
      UNION ALL
      SELECT 140, '1', 'A', '4', 1, 25 FROM dual
      UNION ALL
      SELECT 140, '1', 'A', '5', 1, 25 FROM dual
      UNION ALL
      SELECT 140, '1', 'A', '6', 1, 24 FROM dual
      UNION ALL
      SELECT 140, '1', 'A', '7', 1, 25 FROM dual
      UNION ALL
      SELECT 140, '1', 'A', '8', 1, 24 FROM dual
      UNION ALL
      SELECT 140, '1', 'A', '9', 1, 23 FROM dual
      UNION ALL
      SELECT 140, '1', 'A', '10', 1, 24 FROM dual
      UNION ALL
      SELECT 140, '1', 'A', '11', 1, 23 FROM dual
      UNION ALL
      SELECT 140, '1', 'A', '12', 1, 22 FROM dual
      UNION ALL
      SELECT 140, '1', 'A', '13', 1, 23 FROM dual
      UNION ALL
      SELECT 140, '1', 'A', '14', 1, 22 FROM dual
      UNION ALL
      SELECT 140, '1', 'A', '15', 1, 21 FROM dual
      UNION ALL
      SELECT 130, '1', 'A', '1', 1, 4 FROM dual
      UNION ALL
      SELECT 130, '1', 'C', '1', 22, 4 FROM dual
      UNION ALL
      SELECT 130, '1', 'B', '1', 5, 17 FROM dual
      UNION ALL
      SELECT 130, '1', 'A', '2', 1, 4 FROM dual
      UNION ALL
      SELECT 130, '1', 'C', '2', 22, 4 FROM dual
      UNION ALL
      SELECT 130, '1', 'B', '2', 5, 17 FROM dual
      UNION ALL
      SELECT 130, '1', 'A', '3', 1, 5 FROM dual
      UNION ALL
      SELECT 130, '1', 'C', '3', 23, 5 FROM dual
      UNION ALL
      SELECT 130, '1', 'B', '3', 6, 17 FROM dual
      UNION ALL
      SELECT 130, '1', 'A', '4', 1, 5 FROM dual
      UNION ALL
      SELECT 130, '1', 'C', '4', 22, 5 FROM dual
      UNION ALL
      SELECT 130, '1', 'B', '4', 6, 16 FROM dual
      UNION ALL
      SELECT 130, '1', 'A', '5', 1, 6 FROM dual
      UNION ALL
      SELECT 130, '1', 'C', '5', 24, 6 FROM dual
      UNION ALL
      SELECT 130, '1', 'B', '5', 7, 17 FROM dual
      UNION ALL
      SELECT 130, '1', 'A', '6', 1, 6 FROM dual
      UNION ALL
      SELECT 130, '1', 'C', '6', 23, 6 FROM dual
      UNION ALL
      SELECT 130, '1', 'B', '6', 7, 16 FROM dual
      UNION ALL
      SELECT 130, '1', 'A', '7', 1, 6 FROM dual
      UNION ALL
      SELECT 130, '1', 'C', '7', 24, 6 FROM dual
  ) layout
  CROSS JOIN (SELECT LEVEL + (-1) AS x FROM dual CONNECT BY LEVEL <= 38) n WHERE n.x < layout.qty;

  INSERT INTO seat (venue_id, floor_label, section_name, row_label, seat_number)
  SELECT layout.vid, layout.fl, layout.zone_code, layout.row_code, CAST(layout.first_no + n.x AS VARCHAR2(40))
  FROM (
      SELECT 130 AS vid, '1' AS fl, 'B' AS zone_code, '7' AS row_code, 7 AS first_no, 17 AS qty FROM dual
      UNION ALL
      SELECT 130, '1', 'A', '8', 1, 6 FROM dual
      UNION ALL
      SELECT 130, '1', 'C', '8', 23, 6 FROM dual
      UNION ALL
      SELECT 130, '1', 'B', '8', 7, 16 FROM dual
      UNION ALL
      SELECT 130, '1', 'A', '9', 1, 3 FROM dual
      UNION ALL
      SELECT 130, '1', 'C', '9', 19, 4 FROM dual
      UNION ALL
      SELECT 130, '1', 'B', '9', 4, 15 FROM dual
      UNION ALL
      SELECT 130, '1', 'A', '10', 1, 5 FROM dual
      UNION ALL
      SELECT 130, '1', 'C', '10', 20, 5 FROM dual
      UNION ALL
      SELECT 130, '1', 'B', '10', 6, 14 FROM dual
      UNION ALL
      SELECT 130, '1', 'A', '11', 1, 4 FROM dual
      UNION ALL
      SELECT 130, '1', 'C', '11', 15, 4 FROM dual
      UNION ALL
      SELECT 130, '1', 'B', '11', 5, 10 FROM dual
      UNION ALL
      SELECT 130, '1', 'A', '12', 1, 3 FROM dual
      UNION ALL
      SELECT 130, '1', 'C', '12', 4, 3 FROM dual
      UNION ALL
      SELECT 130, '1', 'A', '13', 1, 4 FROM dual
      UNION ALL
      SELECT 130, '1', 'C', '13', 5, 4 FROM dual
      UNION ALL
      SELECT 130, '2', 'A', 'L', 1, 15 FROM dual
      UNION ALL
      SELECT 130, '2', 'C', 'R', 1, 15 FROM dual
      UNION ALL
      SELECT 140, '2', 'A', 'L', 1, 28 FROM dual
      UNION ALL
      SELECT 140, '2', 'C', 'R', 1, 28 FROM dual
      UNION ALL
      SELECT 140, '2', 'B', 'C', 1, 38 FROM dual
  ) layout
  CROSS JOIN (SELECT LEVEL + (-1) AS x FROM dual CONNECT BY LEVEL <= 38) n WHERE n.x < layout.qty;

  INSERT INTO seat (venue_id, floor_label, section_name, row_label, seat_number)
  SELECT h.venue_id, CAST(f.x AS VARCHAR2(40)),
         CASE WHEN h.free_entry = 1 THEN '자유입장'
              WHEN z.x = 0 THEN '중앙'
              WHEN z.x < 0 THEN '좌측' || ABS(z.x) ELSE '우측' || z.x END,
         CAST(r.x AS VARCHAR2(40)), CAST(c.x AS VARCHAR2(40))
  FROM (
      SELECT venue_id,
          CASE WHEN venue_id IN (4,7,9,10) OR venue_id >= 160 THEN 1 ELSE 0 END AS free_entry,
          CASE WHEN venue_id = 120 THEN 3
               WHEN venue_id IN (2,3,8) OR venue_id BETWEEN 110 AND 127 OR venue_id BETWEEN 140 AND 147 THEN 2 ELSE 1 END AS levels_count,
          CASE WHEN venue_id = 120 THEN 4 WHEN venue_id BETWEEN 121 AND 127 THEN 2
               WHEN venue_id IN (4,6,7,9,10) OR venue_id >= 160 THEN 0 ELSE 1 END AS wings,
          CASE WHEN venue_id = 120 THEN 24 WHEN venue_id BETWEEN 121 AND 127 THEN 16
               WHEN venue_id IN (2,3,8) OR venue_id BETWEEN 110 AND 117 OR venue_id BETWEEN 140 AND 147 THEN 12
               WHEN venue_id IN (4,7,9,10) OR venue_id >= 160 THEN 1 ELSE 7 END AS depth_count,
          CASE WHEN venue_id = 120 THEN 18 WHEN venue_id BETWEEN 121 AND 127 THEN 14
               WHEN venue_id IN (4,7,9,10) OR venue_id >= 160 THEN 80
               WHEN venue_id = 6 THEN 12 ELSE 10 + MOD(venue_id, 3) END AS width_count
      FROM venue WHERE venue_id > 1 AND venue_id NOT IN (110,111,113,114,130,131,133,134,135,136,140,141,151)
  ) h
  CROSS JOIN (SELECT LEVEL + (0) AS x FROM dual CONNECT BY LEVEL <= 3) f
  CROSS JOIN (SELECT LEVEL + (-5) AS x FROM dual CONNECT BY LEVEL <= 9) z
  CROSS JOIN (SELECT LEVEL + (0) AS x FROM dual CONNECT BY LEVEL <= 24) r
  CROSS JOIN (SELECT LEVEL + (0) AS x FROM dual CONNECT BY LEVEL <= 80) c
  WHERE f.x <= h.levels_count AND ABS(z.x) <= h.wings AND r.x <= h.depth_count
    AND c.x <= h.width_count - CASE WHEN z.x = 0 THEN 0 ELSE FLOOR((h.depth_count - r.x) / 4.0) END;

  INSERT INTO seat_grade (performance_id, grade_name, sort_order)
  SELECT p.performance_id, CASE WHEN p.category_id IN (6,7) THEN '입장권'
         WHEN g.x = 1 THEN 'VIP' ELSE '일반' END, g.x
  FROM performance p CROSS JOIN (SELECT LEVEL + (0) AS x FROM dual CONNECT BY LEVEL <= 2) g
  WHERE p.performance_id > 2 AND (p.category_id NOT IN (6,7) OR g.x = 1);

  INSERT INTO session_price (session_id, grade_id, base_amount)
  SELECT ps.session_id, g.grade_id,
         CASE p.category_id WHEN 1 THEN 85000 WHEN 2 THEN 99000 WHEN 3 THEN 45000
              WHEN 4 THEN 65000 WHEN 5 THEN 30000 WHEN 6 THEN 15000 ELSE 0 END
         + CASE WHEN g.grade_name = 'VIP' THEN 10000 ELSE 0 END
  FROM performance_session ps JOIN performance p ON p.performance_id = ps.performance_id
  JOIN seat_grade g ON g.performance_id = p.performance_id
  WHERE p.performance_id > 2;

  INSERT INTO discount_rule (
      performance_id, discount_code, discount_name, discount_type, rate_pct, fixed_amount, valid_from, valid_until, status
  )
  SELECT sales.performance_id, d.discount_code, d.discount_name, d.discount_type, d.rate_pct, d.fixed_amount,
         sales.opens_at, sales.closes_at, 'ACTIVE'
  FROM (
      SELECT ps.performance_id, MIN(ps.booking_opens_at) AS opens_at, MAX(ps.booking_closes_at) AS closes_at
      FROM performance_session ps JOIN session_price sp ON sp.session_id = ps.session_id
      WHERE ps.performance_id > 2
      GROUP BY ps.performance_id
      HAVING MIN(sp.base_amount) > 0
  ) sales
  CROSS JOIN discount_rule d
  WHERE d.performance_id = 1 AND d.discount_id IN (2, 3);

  INSERT INTO cancellation_policy (performance_id, policy_version, same_day_free, effective_from, status)
  SELECT performance_id, 1, 'Y', MIN(booking_opens_at), 'ACTIVE'
  FROM performance_session
  WHERE performance_id > 2
  GROUP BY performance_id;

  INSERT INTO cancellation_fee_rule (
      policy_id, days_before_min, days_before_max,
      fee_type, fee_rate_pct, fee_fixed_amount
  )
  SELECT cp.policy_id,
         r.days_before_min,
         r.days_before_max,
         'RATE',
         r.fee_rate_pct,
         NULL
  FROM cancellation_policy cp
           CROSS JOIN cancellation_fee_rule r
  WHERE cp.performance_id > 2
    AND cp.policy_version = 1
    AND r.policy_id = 1;

  INSERT INTO session_seat (session_id, seat_id, grade_id, status)
  SELECT ps.session_id, s.seat_id, g.grade_id,
         CASE WHEN MOD(s.seat_id * 17 + ps.session_id * 13, 43) < 9 THEN 'BLOCKED' ELSE 'AVAILABLE' END
  FROM performance_session ps JOIN performance p ON p.performance_id = ps.performance_id
  JOIN seat s ON s.venue_id = p.venue_id
  JOIN seat_grade g ON g.performance_id = p.performance_id
   AND g.sort_order = CASE WHEN p.category_id IN (6,7) OR
      (s.floor_label = '1' AND s.row_label IN ('1','2','3','4','A','B','C','D') AND s.section_name IN ('중앙','좌측1','우측1','A','B','C','D','E','가'))
      THEN 1 ELSE 2 END
  WHERE p.performance_id > 2;

  INSERT INTO transfer_policy (performance_id, policy_version, allow_free, allow_paid, allow_designated,
      max_transfer_count, opens_at, closes_at, reissue_fee_amount, buyer_fee_amount,
      buyer_fee_rate_pct, seller_fee_amount, status, created_at, updated_at)
  SELECT performance_id, 1, 'Y', 'Y', 'Y', 1, (v_seed_now + NUMTODSINTERVAL(-365, 'DAY')), MAX(starts_at),
         0, 0, 10, 0, 'ACTIVE', v_seed_now, v_seed_now
  FROM performance_session WHERE performance_id > 2 AND starts_at > v_seed_now GROUP BY performance_id;

  -- 양도 시연용 좌석을 한 번만 선정하고 동일한 식별자로 관련 거래를 생성한다.
  FOR rec IN (
  SELECT CASE WHEN pos = 3 THEN 8000 + d ELSE 7000 + ROW_NUMBER() OVER (ORDER BY pos, d) END AS n,
         CASE WHEN pos = 3 THEN 3 ELSE 5 END AS seller, seats.*
  FROM (
      SELECT ps.session_id, ss.session_seat_id, ps.starts_at, sp.base_amount AS price,
             cp.policy_id AS cancel_id, tp.policy_id AS transfer_id, ps.d,
             ROW_NUMBER() OVER (PARTITION BY ps.session_id ORDER BY ss.session_seat_id) AS pos
      FROM (
          SELECT session_id, performance_id, starts_at, d FROM (
          SELECT candidates.*, ROW_NUMBER() OVER (PARTITION BY d ORDER BY MOD(category_id+d,7), performance_id) AS pick_no FROM (
              SELECT ps.*, p.category_id, (TRUNC(ps.starts_at + INTERVAL '9' HOUR) - TRUNC(v_schedule_date)) AS d,
                     ROW_NUMBER() OVER (PARTITION BY ps.performance_id ORDER BY ps.starts_at) AS seq
              FROM performance_session ps JOIN performance p ON p.performance_id = ps.performance_id
              WHERE ps.performance_id >= 1100 AND ps.status = 'OPEN' AND p.status = 'PUBLISHED'
                AND ps.booking_opens_at <= (v_seed_now + NUMTODSINTERVAL(-3, 'DAY'))
                AND EXISTS (SELECT 1 FROM session_price pr WHERE pr.session_id = ps.session_id AND pr.base_amount > 0)
          ) candidates WHERE seq = 1 AND d IN (3,4,5,7,8,10,12,14,18,21,28,
              CASE WHEN v_schedule_date = DATE '2026-12-19' THEN 6 ELSE 2 END)
            AND (starts_at + NUMTODSINTERVAL(9, 'HOUR')) >= TIMESTAMP '2026-12-22 00:00:00'
          ) WHERE pick_no = 1
      ) ps
      JOIN session_seat ss ON ss.session_id = ps.session_id AND ss.status = 'AVAILABLE'
      JOIN session_price sp ON sp.session_id = ss.session_id AND sp.grade_id = ss.grade_id
      JOIN cancellation_policy cp ON cp.performance_id = ps.performance_id
      JOIN transfer_policy tp ON tp.performance_id = ps.performance_id
      WHERE sp.base_amount > 0
  ) seats WHERE pos <= 2 OR (pos = 3 AND d IN (2,3,5,6,7,10,14))
  ) LOOP
      UPDATE session_seat SET status = 'SOLD' WHERE session_seat_id = rec.session_seat_id;
      INSERT INTO reservation (reservation_id,reservation_no,member_id,session_id,cancel_policy_id,status,hold_expires_at,confirmed_at,created_at,updated_at,idempotency_key)
      VALUES (rec.n,'DEMO-R-'||rec.n,rec.seller,rec.session_id,rec.cancel_id,'CONFIRMED',(v_bought + NUMTODSINTERVAL(9, 'MINUTE')),v_bought,(v_bought + NUMTODSINTERVAL(-1, 'MINUTE')),v_bought,'demo-r-'||rec.n);
      INSERT INTO reservation_item (reservation_item_id,reservation_id,session_seat_id,face_amount,status,created_at,updated_at)
      VALUES (rec.n,rec.n,rec.session_seat_id,rec.price,'VALID',v_bought,v_bought);
      INSERT INTO payment (payment_id,payment_no,reservation_id,payer_member_id,payment_method,amount,status,idempotency_key,provider_transaction_id,approved_at,created_at,updated_at)
      VALUES (rec.n,'DEMO-P-'||rec.n,rec.n,rec.seller,'CARD',rec.price,'APPROVED','demo-p-'||rec.n,'MOCK-P-'||rec.n,v_bought,v_bought,v_bought);
      INSERT INTO payment_history (event_id,payment_id,event_type,from_status,to_status,result_code,occurred_at)
      VALUES (rec.n,rec.n,'APPROVED','PENDING','APPROVED','MOCK_APPROVED',v_bought);
      INSERT INTO ticket (ticket_id,ticket_no,reservation_item_id,owner_member_id,status,issued_at,updated_at)
      VALUES (rec.n,'DEMO-T-'||rec.n,rec.n,rec.seller,CASE WHEN rec.pos=3 THEN 'ACTIVE' ELSE 'LOCKED' END,v_bought,v_seed_now);
      INSERT INTO ticket_access_code (access_code_id,ticket_id,code_version,token_hash,status,issued_at)
      VALUES (rec.n,rec.n,1,'H2-SEED-'||rec.n,'ACTIVE',v_bought);
      IF rec.pos <= 2 THEN
      INSERT INTO transfer_listing (listing_id,ticket_id,seller_id,policy_id,matching_type,price_cap_amount,asking_price,status,expires_at,created_at,updated_at,seller_agreed_at,seller_terms_version)
      VALUES (rec.n,rec.n,5,rec.transfer_id,'PUBLIC',rec.price,CASE WHEN MOD(rec.n,11)=0 THEN 0 ELSE FLOOR(rec.price*(65+MOD(rec.n,8)*5)/100) END,
             'OPEN',LEAST((rec.starts_at + NUMTODSINTERVAL(-1, 'HOUR')),(v_seed_now + NUMTODSINTERVAL(CASE WHEN rec.d=2 THEN 20 ELSE (rec.d-1)*24 END, 'HOUR'))),
             (v_seed_now + NUMTODSINTERVAL(7000-rec.n, 'MINUTE')),(v_seed_now + NUMTODSINTERVAL(7000-rec.n, 'MINUTE')),(v_seed_now + NUMTODSINTERVAL(7000-rec.n, 'MINUTE')),'1.2');
      INSERT INTO transfer_status_history (history_id,listing_id,to_status,reason_code,actor_id,occurred_at)
      VALUES (rec.n,rec.n,'OPEN','REGISTERED',5,(v_seed_now + NUMTODSINTERVAL(7000-rec.n, 'MINUTE')));
      END IF;
  END LOOP;

  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title,
      poster_path, description, status, rejection_reason) VALUES (9101, 1, 3, 130, 'ops-9101', '음악극 설강화 · 서울 특별공연', '/react/images/performance/poster/play/001.jpg',
       '세종M씨어터 특별공연의 판매 대행을 의뢰합니다.', 'PENDING', NULL);
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title,
      poster_path, description, status, rejection_reason) VALUES (9102, 1, 3, 134, 'ops-9102', '두 번째 아이 · 대전 특별공연', '/react/images/performance/poster/play/002.jpg',
       '대전예술의전당 앙상블홀 특별공연입니다.', 'REJECTED', '공연 소개에 관람 권장 연령을 추가해 주세요.');
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title,
      poster_path, description, status, rejection_reason) VALUES (9103, 1, 3, 133, 'ops-9103', '슛 더 크로우 · 인천 특별공연', '/react/images/performance/poster/play/003.jpg',
       '인천문화예술회관 소공연장 특별공연입니다.', 'PUBLISHED', NULL);
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title,
      poster_path, description, status, rejection_reason) VALUES (9104, 1, 3, 135, 'ops-9104', '포쉬 · 광주 특별공연', '/react/images/performance/poster/play/004.jpg',
       '광주예술의전당 소극장 특별공연입니다.', 'PUBLISHED', NULL);
  INSERT INTO performance (performance_id, organizer_id, category_id, venue_id, slug, title,
      poster_path, description, status, rejection_reason) VALUES (9105, 2, 6, 10, 'ops-9105', '헌토피아 헌트 슬로넴 · 서울 특별전', '/react/images/performance/poster/exhibition/001.jpg',
       '12월 24일 오전 9시부터 오후 9시까지 서울 서화관에서 자유롭게 관람하는 특별전입니다.', 'PUBLISHED', NULL);

  INSERT INTO performance_session (session_id, performance_id, starts_at, ends_at, booking_opens_at,
      booking_closes_at, cancel_closes_at, max_tickets_per_member, status) VALUES (9103, 9103, (v_seed_now + NUMTODSINTERVAL(30, 'MINUTE')), (v_seed_now + NUMTODSINTERVAL(150, 'MINUTE')),
       (v_seed_now + NUMTODSINTERVAL(-7, 'DAY')), (v_seed_now + NUMTODSINTERVAL(-30, 'MINUTE')), (v_seed_now + NUMTODSINTERVAL(-1, 'DAY')), 2, 'CLOSED');
  INSERT INTO performance_session (session_id, performance_id, starts_at, ends_at, booking_opens_at,
      booking_closes_at, cancel_closes_at, max_tickets_per_member, status) VALUES (9104, 9104, (v_seed_now + NUMTODSINTERVAL(7, 'DAY')), (v_seed_now + NUMTODSINTERVAL(170, 'HOUR')),
       (v_seed_now + NUMTODSINTERVAL(-7, 'DAY')), (v_seed_now + NUMTODSINTERVAL(167, 'HOUR')), (v_seed_now + NUMTODSINTERVAL(6, 'DAY')), 2, 'OPEN');
  INSERT INTO performance_session (session_id, performance_id, starts_at, ends_at, booking_opens_at,
      booking_closes_at, cancel_closes_at, max_tickets_per_member, status) VALUES (9105, 9105, TIMESTAMP '2026-12-24 00:00:00', TIMESTAMP '2026-12-24 12:00:00',
       TIMESTAMP '2026-12-01 00:00:00', TIMESTAMP '2026-12-23 23:00:00', TIMESTAMP '2026-12-23 00:00:00', 2,
       CASE WHEN v_seed_now >= TIMESTAMP '2026-12-24 12:00:00' THEN 'COMPLETED'
            WHEN v_seed_now >= TIMESTAMP '2026-12-23 23:00:00' THEN 'CLOSED' ELSE 'OPEN' END);

  INSERT INTO seat_grade (grade_id, performance_id, grade_name, sort_order)
  VALUES (9103,9103,'일반',1);
  INSERT INTO seat_grade (grade_id, performance_id, grade_name, sort_order)
  VALUES (9104,9104,'일반',1);
  INSERT INTO seat_grade (grade_id, performance_id, grade_name, sort_order)
  VALUES (9105,9105,'자유입장',1);
  INSERT INTO session_price (price_id, session_id, grade_id, base_amount)
  VALUES (9103,9103,9103,45000);
  INSERT INTO session_price (price_id, session_id, grade_id, base_amount)
  VALUES (9104,9104,9104,45000);
  INSERT INTO session_price (price_id, session_id, grade_id, base_amount)
  VALUES (9105,9105,9105,15000);
  INSERT INTO session_seat (session_id, seat_id, grade_id, status)
  SELECT p.performance_id, s.seat_id, p.performance_id, 'AVAILABLE'
  FROM performance p JOIN seat s ON s.venue_id=p.venue_id AND s.status='ACTIVE'
  WHERE p.performance_id IN (9103,9104,9105);

  INSERT INTO cancellation_policy (policy_id,performance_id,policy_version,same_day_free,effective_from,status)
  SELECT performance_id,performance_id,1,'Y',booking_opens_at,'ACTIVE'
  FROM performance_session WHERE session_id IN (9103,9104,9105);
  INSERT INTO cancellation_fee_rule (policy_id,days_before_min,days_before_max,fee_type,fee_rate_pct,fee_fixed_amount)
  SELECT cp.policy_id,r.days_before_min,r.days_before_max,r.fee_type,r.fee_rate_pct,r.fee_fixed_amount
  FROM cancellation_policy cp CROSS JOIN cancellation_fee_rule r
  WHERE cp.policy_id IN (9103,9104,9105) AND r.policy_id=1;
  INSERT INTO transfer_policy (policy_id,performance_id,policy_version,allow_free,allow_paid,allow_designated,
      max_transfer_count,opens_at,closes_at,reissue_fee_amount,buyer_fee_amount,buyer_fee_rate_pct,seller_fee_amount,status)
  SELECT performance_id,performance_id,1,'Y','Y','Y',1,booking_opens_at,starts_at,0,0,10,0,'ACTIVE'
  FROM performance_session WHERE session_id IN (9103,9104,9105);

  INSERT INTO reservation (reservation_id,reservation_no,member_id,session_id,cancel_policy_id,status,hold_expires_at,confirmed_at,created_at,updated_at,idempotency_key)
  SELECT x,'OPS-R-'||x,x-9100,9103,9103,'CONFIRMED',(v_bought + NUMTODSINTERVAL(9, 'MINUTE')),v_bought,
         (v_bought + NUMTODSINTERVAL(-1, 'MINUTE')),v_bought,'ops-r-'||x FROM (SELECT LEVEL + (9102) AS x FROM dual CONNECT BY LEVEL <= 2);
  INSERT INTO reservation_item (reservation_item_id,reservation_id,session_seat_id,face_amount,status,created_at,updated_at)
  SELECT n,n,session_seat_id,45000,'VALID',v_bought,v_bought FROM (
      SELECT 9102 + ROW_NUMBER() OVER (ORDER BY seat_id) AS n, session_seat_id
      FROM session_seat WHERE session_id=9103
  ) chosen WHERE n<=9104;
  UPDATE session_seat SET status='SOLD' WHERE session_seat_id IN
      (SELECT session_seat_id FROM reservation_item WHERE reservation_item_id IN (9103,9104));
  INSERT INTO payment (payment_id,payment_no,reservation_id,payer_member_id,payment_method,amount,status,idempotency_key,provider_transaction_id,approved_at,created_at,updated_at)
  SELECT x,'OPS-P-'||x,x,x-9100,'CARD',45000,'APPROVED','ops-p-'||x,'MOCK-OPS-'||x,v_bought,v_bought,v_bought
  FROM (SELECT LEVEL + (9102) AS x FROM dual CONNECT BY LEVEL <= 2);
  INSERT INTO payment_history (event_id,payment_id,event_type,from_status,to_status,result_code,occurred_at)
  SELECT x,x,'APPROVED','PENDING','APPROVED','MOCK_APPROVED',v_bought FROM (SELECT LEVEL + (9102) AS x FROM dual CONNECT BY LEVEL <= 2);
  INSERT INTO ticket (ticket_id,ticket_no,reservation_item_id,owner_member_id,status,issued_at,used_at,updated_at)
  VALUES (9103,'OPS-T-9103',9103,3,'ACTIVE',v_bought,NULL,v_seed_now);
  INSERT INTO ticket (ticket_id,ticket_no,reservation_item_id,owner_member_id,status,issued_at,used_at,updated_at)
  VALUES (9104,'OPS-T-9104',9104,4,'USED',v_bought,v_seed_now,v_seed_now);
  INSERT INTO ticket_access_code (access_code_id,ticket_id,code_version,token_hash,status,issued_at,used_at)
  VALUES (9103,9103,1,'H2-SEED-9103','ACTIVE',v_bought,NULL);
  INSERT INTO ticket_access_code (access_code_id,ticket_id,code_version,token_hash,status,issued_at,used_at)
  VALUES (9104,9104,1,'H2-USED-9104','USED',v_bought,v_seed_now);

  INSERT INTO reservation (reservation_id,reservation_no,member_id,session_id,cancel_policy_id,status,hold_expires_at,confirmed_at,created_at,updated_at,idempotency_key)
  SELECT x,'OPS-R-'||x,x-9102,9105,9105,'CONFIRMED',(v_exhibit_bought + NUMTODSINTERVAL(9, 'MINUTE')),v_exhibit_bought,
         (v_exhibit_bought + NUMTODSINTERVAL(-1, 'MINUTE')),v_exhibit_bought,'ops-r-'||x FROM (SELECT LEVEL + (9104) AS x FROM dual CONNECT BY LEVEL <= 2);
  INSERT INTO reservation_item (reservation_item_id,reservation_id,session_seat_id,face_amount,status,created_at,updated_at)
  SELECT n,n,session_seat_id,15000,'VALID',v_exhibit_bought,v_exhibit_bought FROM (
      SELECT 9104 + ROW_NUMBER() OVER (ORDER BY seat_id) AS n, session_seat_id
      FROM session_seat WHERE session_id=9105
  ) chosen WHERE n<=9106;
  UPDATE session_seat SET status='SOLD' WHERE session_seat_id IN
      (SELECT session_seat_id FROM reservation_item WHERE reservation_item_id IN (9105,9106));
  INSERT INTO payment (payment_id,payment_no,reservation_id,payer_member_id,payment_method,amount,status,idempotency_key,provider_transaction_id,approved_at,created_at,updated_at)
  SELECT x,'OPS-P-'||x,x,x-9102,'CARD',15000,'APPROVED','ops-p-'||x,'MOCK-OPS-'||x,v_exhibit_bought,v_exhibit_bought,v_exhibit_bought
  FROM (SELECT LEVEL + (9104) AS x FROM dual CONNECT BY LEVEL <= 2);
  INSERT INTO payment_history (event_id,payment_id,event_type,from_status,to_status,result_code,occurred_at)
  SELECT x,x,'APPROVED','PENDING','APPROVED','MOCK_APPROVED',v_exhibit_bought FROM (SELECT LEVEL + (9104) AS x FROM dual CONNECT BY LEVEL <= 2);
  INSERT INTO ticket (ticket_id,ticket_no,reservation_item_id,owner_member_id,status,issued_at,updated_at)
  SELECT x,'OPS-T-'||x,x,x-9102,'ACTIVE',v_exhibit_bought,v_exhibit_bought FROM (SELECT LEVEL + (9104) AS x FROM dual CONNECT BY LEVEL <= 2);
  INSERT INTO ticket_access_code (access_code_id,ticket_id,code_version,token_hash,status,issued_at)
  SELECT x,x,1,'H2-SEED-'||x,'ACTIVE',v_exhibit_bought FROM (SELECT LEVEL + (9104) AS x FROM dual CONNECT BY LEVEL <= 2);

  SELECT COUNT(*) INTO v_rows FROM banner;
  IF v_rows <> 4 THEN
    RAISE_APPLICATION_ERROR(-20004, 'Unexpected banner count.');
  END IF;
END;
/
COMMIT;
PROMPT StageLink seed committed.
WHENEVER SQLERROR CONTINUE
