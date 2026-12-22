-- StageLink / 기존 H2 호환 DDL로 만든 Oracle 스키마 전환 전용
-- SQL Developer에서 STAGE@FREEPDB1 새 연결로 F5. 실행 전 백업하고 서버 및 쓰기 작업 중지.
-- Oracle DDL은 자동 커밋된다. 오류 시 쓰기를 재개하지 말고 원인 수정 후 이 파일을 다시 실행한다.
-- 실제 데이터 컬럼 삭제, 데이터 변경, 초기 데이터 재입력 없음. 계산 전용 가상 컬럼만 교체.
SET DEFINE OFF
SET SERVEROUTPUT ON
SET SQLBLANKLINES ON
WHENEVER SQLERROR EXIT FAILURE ROLLBACK

DECLARE
  TYPE counts IS TABLE OF NUMBER INDEX BY VARCHAR2(128);
  before_rows counts;
  actual_rows NUMBER;
  tbl VARCHAR2(128);
  changes NUMBER := 0;
  verified NUMBER := 0;
  phase NUMBER;
  stmt VARCHAR2(32767);

  PROCEDURE apply_ddl(sql_text VARCHAR2) IS
  BEGIN
    DBMS_OUTPUT.PUT_LINE(sql_text);
    EXECUTE IMMEDIATE sql_text;
    changes := changes + 1;
  END;

  PROCEDURE check_rows(t VARCHAR2) IS
  BEGIN
    EXECUTE IMMEDIATE 'SELECT COUNT(*) FROM ' || t INTO actual_rows;
    IF phase = 1 THEN
      before_rows(t) := actual_rows;
    ELSIF phase = 3 AND before_rows(t) <> actual_rows THEN
      RAISE_APPLICATION_ERROR(-20002, 'Row count changed: ' || t);
    END IF;
  END;

  PROCEDURE modify_column(c VARCHAR2, chars NUMBER DEFAULT NULL) IS
    typ VARCHAR2(128);
    units VARCHAR2(1);
    len NUMBER;
    def LONG;
    clause VARCHAR2(500);
  BEGIN
    SELECT data_type, char_used, char_length, data_default
      INTO typ, units, len, def
      FROM user_tab_cols
     WHERE table_name = UPPER(tbl) AND column_name = UPPER(c)
       AND virtual_column = 'NO' AND hidden_column = 'NO';
    IF chars IS NOT NULL THEN
      IF typ <> 'VARCHAR2' OR len <> chars THEN
        RAISE_APPLICATION_ERROR(-20003, 'Unexpected type or length: ' || tbl || '.' || c);
      END IF;
      IF units = 'B' THEN
        clause := c || ' VARCHAR2(' || chars || ' CHAR)';
      END IF;
    ELSE
      IF typ <> 'TIMESTAMP(6)' THEN
        RAISE_APPLICATION_ERROR(-20004, 'Unexpected timestamp: ' || tbl || '.' || c);
      END IF;
      IF NVL(REGEXP_REPLACE(UPPER(TRIM(def)), '[[:space:]"]', ''), '-') <> 'SYS_EXTRACT_UTC(SYSTIMESTAMP)' THEN
        clause := c || ' DEFAULT SYS_EXTRACT_UTC(SYSTIMESTAMP)';
      END IF;
    END IF;
    IF clause IS NOT NULL THEN
      IF phase = 3 THEN
        RAISE_APPLICATION_ERROR(-20005, 'Column verification failed: ' || tbl || '.' || c);
      END IF;
      IF stmt IS NOT NULL THEN stmt := stmt || ', '; END IF;
      stmt := stmt || clause;
    END IF;
    IF phase = 3 THEN verified := verified + 1; END IF;
  END;

  PROCEDURE old_key(c VARCHAR2, idx VARCHAR2, expr VARCHAR2) IS
    v_virtual VARCHAR2(3);
    n NUMBER;
    present NUMBER;
  BEGIN
    SELECT COUNT(*), MAX(virtual_column) INTO present, v_virtual FROM user_tab_cols
     WHERE table_name = UPPER(tbl) AND column_name = UPPER(c);
    IF present > 0 AND (v_virtual <> 'YES' OR phase = 3) THEN
      RAISE_APPLICATION_ERROR(-20006, 'Check column: ' || tbl || '.' || c);
    END IF;
    IF phase = 1 AND present > 0 THEN
      EXECUTE IMMEDIATE 'SELECT COUNT(*) FROM ' || tbl ||
        ' WHERE DECODE(' || c || ', (' || expr || '), 1, 0) = 0' INTO n;
      IF n <> 0 THEN RAISE_APPLICATION_ERROR(-20007, 'Key mismatch: ' || idx); END IF;
      SELECT COUNT(*) INTO n FROM user_ind_columns
       WHERE table_name = UPPER(tbl) AND column_name = UPPER(c)
         AND index_name <> UPPER(idx) AND NOT (tbl = 'settlement_account' AND index_name IN
          (SELECT index_name FROM user_constraints WHERE table_name = 'SETTLEMENT_ACCOUNT' AND constraint_type = 'U'));
      IF n > 0 THEN RAISE_APPLICATION_ERROR(-20008, 'Additional index: ' || c); END IF;
    END IF;
    IF phase = 2 AND present > 0 THEN
      -- 단일 가상 컬럼에 걸린 기존 고유 인덱스도 함께 제거된다.
      apply_ddl('ALTER TABLE ' || tbl || ' DROP COLUMN ' || c);
    END IF;
  END;

  PROCEDURE new_key(idx VARCHAR2, expr VARCHAR2) IS
    n NUMBER;
  BEGIN
    SELECT COUNT(*) INTO n FROM user_indexes WHERE index_name = UPPER(idx);
    IF phase = 2 AND n = 0 THEN
      apply_ddl('CREATE UNIQUE INDEX ' || idx || ' ON ' || tbl || ' (' || expr || ')');
    END IF;
    IF phase = 3 THEN
      SELECT COUNT(*) INTO n FROM user_indexes WHERE index_name = UPPER(idx)
       AND table_name = UPPER(tbl) AND uniqueness = 'UNIQUE'
       AND index_type = 'FUNCTION-BASED NORMAL' AND status = 'VALID';
      IF n <> 1 THEN RAISE_APPLICATION_ERROR(-20009, 'Index verification failed: ' || idx); END IF;
    END IF;
  END;
BEGIN
  IF USER <> 'STAGE' OR SYS_CONTEXT('USERENV','CON_NAME') <> 'FREEPDB1'
      OR SYS_CONTEXT('USERENV','CURRENT_SCHEMA') <> 'STAGE' THEN
    RAISE_APPLICATION_ERROR(-20001, 'Connect as STAGE to FREEPDB1.');
  END IF;
  -- 1 사전 검사 / 2 테이블별 변경 / 3 행 수, 컬럼, 고유 인덱스 검증
  FOR step_no IN 1..3 LOOP
    phase := step_no;
    DBMS_OUTPUT.PUT_LINE('Phase ' || phase);
    tbl := 'member';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('login_id', 50);
    modify_column('password_hash', 255);
    modify_column('member_name', 50);
    modify_column('email', 254);
    modify_column('phone', 20);
    modify_column('role', 30);
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'member_restriction';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('restriction_type', 30);
    modify_column('reason', 500);
    modify_column('release_reason', 500);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'organizer';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('business_number', 10);
    modify_column('organizer_name', 100);
    modify_column('contact_phone', 20);
    modify_column('contact_email', 254);
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'category';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('category_code', 30);
    modify_column('category_name', 80);
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'venue';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('venue_name', 200);
    modify_column('region_code', 30);
    modify_column('address', 300);
    modify_column('contact_phone', 20);
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'seat';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('floor_label', 20);
    modify_column('section_name', 50);
    modify_column('row_label', 10);
    modify_column('seat_number', 10);
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'performance';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('slug', 100);
    modify_column('title', 200);
    modify_column('subtitle', 200);
    modify_column('poster_path', 1000);
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    modify_column('rejection_reason', 500);
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'performance_session';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'seat_grade';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('grade_name', 50);
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'session_price';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'session_seat';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'discount_rule';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('discount_code', 30);
    modify_column('discount_name', 100);
    modify_column('discount_type', 30);
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'reservation';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('reservation_no', 40);
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    modify_column('idempotency_key', 100);
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'reservation_item';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    old_key('h2_unique_1', 'uk_ritem_live_seat', 'CASE WHEN status IN (''PENDING'', ''VALID'') THEN session_seat_id ELSE NULL END');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;
    new_key('uk_ritem_live_seat', 'CASE WHEN status IN (''PENDING'', ''VALID'') THEN session_seat_id ELSE NULL END');

    tbl := 'ticket';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('ticket_no', 40);
    modify_column('status', 30);
    modify_column('issued_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'ticket_access_code';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('token_hash', 64);
    modify_column('status', 30);
    modify_column('issued_at');
    old_key('h2_unique_1', 'uk_credential_active', 'CASE WHEN status = ''ACTIVE'' THEN ticket_id ELSE NULL END');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;
    new_key('uk_credential_active', 'CASE WHEN status = ''ACTIVE'' THEN ticket_id ELSE NULL END');

    tbl := 'transfer_policy';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    old_key('h2_unique_1', 'uk_transfer_policy_active', 'CASE WHEN status = ''ACTIVE'' THEN performance_id ELSE NULL END');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;
    new_key('uk_transfer_policy_active', 'CASE WHEN status = ''ACTIVE'' THEN performance_id ELSE NULL END');

    tbl := 'transfer_listing';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('seller_terms_version', 30);
    modify_column('matching_type', 30);
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    old_key('h2_unique_1', 'uk_listing_active_ticket', 'CASE WHEN status IN (''OPEN'', ''LOCKED'') THEN ticket_id ELSE NULL END');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;
    new_key('uk_listing_active_ticket', 'CASE WHEN status IN (''OPEN'', ''LOCKED'') THEN ticket_id ELSE NULL END');

    tbl := 'transfer_order';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('buyer_terms_version', 30);
    modify_column('order_no', 40);
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    modify_column('idempotency_key', 100);
    old_key('h2_unique_1', 'uk_torder_active_listing', 'CASE WHEN status IN ( ''PENDING_ACCEPTANCE'', ''PENDING_PAYMENT'', ''PAID'', ''COMPLETED'' ) THEN listing_id ELSE NULL END');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;
    new_key('uk_torder_active_listing', 'CASE WHEN status IN ( ''PENDING_ACCEPTANCE'', ''PENDING_PAYMENT'', ''PAID'', ''COMPLETED'' ) THEN listing_id ELSE NULL END');

    tbl := 'ticket_transfer_history';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('occurred_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'transfer_status_history';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('from_status', 30);
    modify_column('to_status', 30);
    modify_column('reason_code', 40);
    modify_column('occurred_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'cancellation_policy';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    old_key('h2_unique_1', 'uk_cancel_policy_active', 'CASE WHEN status = ''ACTIVE'' THEN performance_id ELSE NULL END');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;
    new_key('uk_cancel_policy_active', 'CASE WHEN status = ''ACTIVE'' THEN performance_id ELSE NULL END');

    tbl := 'cancellation_fee_rule';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('fee_type', 30);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'cancellation';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('cancellation_no', 40);
    modify_column('reason_code', 40);
    modify_column('reason_detail', 500);
    modify_column('status', 30);
    modify_column('idempotency_key', 100);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'cancellation_item';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('created_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'payment';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('payment_no', 40);
    modify_column('payment_method', 30);
    modify_column('status', 30);
    modify_column('idempotency_key', 100);
    modify_column('provider_transaction_id', 200);
    modify_column('failure_code', 50);
    modify_column('created_at');
    modify_column('updated_at');
    old_key('h2_unique_1', 'uk_payment_res_live', 'CASE WHEN status IN (''PENDING'', ''APPROVED'') THEN reservation_id ELSE NULL END');
    old_key('h2_unique_2', 'uk_payment_transfer_live', 'CASE WHEN status IN (''PENDING'', ''APPROVED'') THEN transfer_order_id ELSE NULL END');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;
    new_key('uk_payment_res_live', 'CASE WHEN status IN (''PENDING'', ''APPROVED'') THEN reservation_id ELSE NULL END');
    new_key('uk_payment_transfer_live', 'CASE WHEN status IN (''PENDING'', ''APPROVED'') THEN transfer_order_id ELSE NULL END');

    tbl := 'payment_history';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('event_type', 30);
    modify_column('from_status', 30);
    modify_column('to_status', 30);
    modify_column('result_code', 50);
    modify_column('provider_event_ref', 150);
    modify_column('occurred_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'refund';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('refund_no', 40);
    modify_column('status', 30);
    modify_column('idempotency_key', 100);
    modify_column('provider_refund_id', 150);
    modify_column('failure_code', 50);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'settlement_account';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('bank_code', 10);
    modify_column('account_number', 255);
    modify_column('account_holder', 100);
    modify_column('status', 20);
    old_key('active_member', 'uk_account_verified', 'CASE WHEN status = ''VERIFIED'' THEN member_id END');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;
    new_key('uk_account_verified', 'CASE WHEN status = ''VERIFIED'' THEN member_id END');

    tbl := 'settlement';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('provider_payout_id', 150);
    modify_column('idempotency_key', 100);
    modify_column('failure_code', 50);
    modify_column('status', 30);
    modify_column('hold_reason', 500);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'wishlist';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('created_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'review';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('title', 100);
    modify_column('content', 1000);
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'banner';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('title', 200);
    modify_column('image_path', 1000);
    modify_column('link_path', 500);
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'notice';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('title', 200);
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'faq';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('category_code', 30);
    modify_column('question', 300);
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'inquiry';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('category_code', 30);
    modify_column('title', 200);
    modify_column('status', 30);
    modify_column('created_at');
    modify_column('updated_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'inquiry_reply';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('created_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;

    tbl := 'notification';
    stmt := NULL;
    IF phase <> 2 THEN check_rows(tbl); END IF;
    modify_column('email_status', 20);
    modify_column('notification_type', 30);
    modify_column('title', 200);
    modify_column('content', 500);
    modify_column('created_at');
    IF phase = 2 AND stmt IS NOT NULL THEN apply_ddl('ALTER TABLE ' || tbl || ' MODIFY (' || stmt || ')'); END IF;
  END LOOP;
  DBMS_OUTPUT.PUT_LINE('OK: tables=' || before_rows.COUNT || ', column checks=' || verified || ', DDL=' || changes);
END;
/
WHENEVER SQLERROR CONTINUE
SELECT table_name, column_name, char_length, char_used, data_length
FROM user_tab_columns
WHERE (table_name = 'MEMBER' AND column_name = 'MEMBER_NAME')
   OR (table_name = 'PERFORMANCE' AND column_name IN ('TITLE','SUBTITLE'))
ORDER BY table_name, column_name;

SELECT char_used, COUNT(*) AS varchar2_count FROM user_tab_columns
WHERE data_type = 'VARCHAR2' GROUP BY char_used;

SELECT table_name, constraint_name, status, validated FROM user_constraints
WHERE status <> 'ENABLED' OR validated <> 'VALIDATED';
SELECT index_name, status FROM user_indexes WHERE status <> 'VALID';
