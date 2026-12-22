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
-- 테이블별 입력 건수와 비활성 제약조건, 인덱스 상태를 확인한다.
SELECT 'MEMBER' AS table_name, COUNT(*) AS row_count FROM member
UNION ALL
SELECT 'MEMBER_RESTRICTION' AS table_name, COUNT(*) AS row_count FROM member_restriction
UNION ALL
SELECT 'ORGANIZER' AS table_name, COUNT(*) AS row_count FROM organizer
UNION ALL
SELECT 'CATEGORY' AS table_name, COUNT(*) AS row_count FROM category
UNION ALL
SELECT 'VENUE' AS table_name, COUNT(*) AS row_count FROM venue
UNION ALL
SELECT 'SEAT' AS table_name, COUNT(*) AS row_count FROM seat
UNION ALL
SELECT 'PERFORMANCE' AS table_name, COUNT(*) AS row_count FROM performance
UNION ALL
SELECT 'PERFORMANCE_SESSION' AS table_name, COUNT(*) AS row_count FROM performance_session
UNION ALL
SELECT 'SEAT_GRADE' AS table_name, COUNT(*) AS row_count FROM seat_grade
UNION ALL
SELECT 'SESSION_PRICE' AS table_name, COUNT(*) AS row_count FROM session_price
UNION ALL
SELECT 'SESSION_SEAT' AS table_name, COUNT(*) AS row_count FROM session_seat
UNION ALL
SELECT 'DISCOUNT_RULE' AS table_name, COUNT(*) AS row_count FROM discount_rule
UNION ALL
SELECT 'RESERVATION' AS table_name, COUNT(*) AS row_count FROM reservation
UNION ALL
SELECT 'RESERVATION_ITEM' AS table_name, COUNT(*) AS row_count FROM reservation_item
UNION ALL
SELECT 'TICKET' AS table_name, COUNT(*) AS row_count FROM ticket
UNION ALL
SELECT 'TICKET_ACCESS_CODE' AS table_name, COUNT(*) AS row_count FROM ticket_access_code
UNION ALL
SELECT 'TRANSFER_POLICY' AS table_name, COUNT(*) AS row_count FROM transfer_policy
UNION ALL
SELECT 'TRANSFER_LISTING' AS table_name, COUNT(*) AS row_count FROM transfer_listing
UNION ALL
SELECT 'TRANSFER_ORDER' AS table_name, COUNT(*) AS row_count FROM transfer_order
UNION ALL
SELECT 'TICKET_TRANSFER_HISTORY' AS table_name, COUNT(*) AS row_count FROM ticket_transfer_history
UNION ALL
SELECT 'TRANSFER_STATUS_HISTORY' AS table_name, COUNT(*) AS row_count FROM transfer_status_history
UNION ALL
SELECT 'CANCELLATION_POLICY' AS table_name, COUNT(*) AS row_count FROM cancellation_policy
UNION ALL
SELECT 'CANCELLATION_FEE_RULE' AS table_name, COUNT(*) AS row_count FROM cancellation_fee_rule
UNION ALL
SELECT 'CANCELLATION' AS table_name, COUNT(*) AS row_count FROM cancellation
UNION ALL
SELECT 'CANCELLATION_ITEM' AS table_name, COUNT(*) AS row_count FROM cancellation_item
UNION ALL
SELECT 'PAYMENT' AS table_name, COUNT(*) AS row_count FROM payment
UNION ALL
SELECT 'PAYMENT_HISTORY' AS table_name, COUNT(*) AS row_count FROM payment_history
UNION ALL
SELECT 'REFUND' AS table_name, COUNT(*) AS row_count FROM refund
UNION ALL
SELECT 'SETTLEMENT_ACCOUNT' AS table_name, COUNT(*) AS row_count FROM settlement_account
UNION ALL
SELECT 'SETTLEMENT' AS table_name, COUNT(*) AS row_count FROM settlement
UNION ALL
SELECT 'WISHLIST' AS table_name, COUNT(*) AS row_count FROM wishlist
UNION ALL
SELECT 'REVIEW' AS table_name, COUNT(*) AS row_count FROM review
UNION ALL
SELECT 'BANNER' AS table_name, COUNT(*) AS row_count FROM banner
UNION ALL
SELECT 'NOTICE' AS table_name, COUNT(*) AS row_count FROM notice
UNION ALL
SELECT 'FAQ' AS table_name, COUNT(*) AS row_count FROM faq
UNION ALL
SELECT 'INQUIRY' AS table_name, COUNT(*) AS row_count FROM inquiry
UNION ALL
SELECT 'INQUIRY_REPLY' AS table_name, COUNT(*) AS row_count FROM inquiry_reply
UNION ALL
SELECT 'NOTIFICATION' AS table_name, COUNT(*) AS row_count FROM notification
ORDER BY table_name;

SELECT table_name, constraint_name, status, validated FROM user_constraints
WHERE status <> 'ENABLED' OR validated <> 'VALIDATED';

SELECT index_name, status FROM user_indexes WHERE status <> 'VALID';

SELECT COUNT(*) AS performances, COUNT(poster_path) AS with_poster,
       COUNT(DISTINCT poster_path) AS distinct_posters FROM performance;

SELECT sort_order, title, image_path, link_path FROM banner ORDER BY sort_order;
WHENEVER SQLERROR CONTINUE
