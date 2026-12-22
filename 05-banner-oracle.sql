-- STAGE 계정에서 기존 기본 배너만 변경합니다. 결과 확인 후 COMMIT 또는 ROLLBACK.
UPDATE banner SET title = '사이먼 도미닉 〈SIMON SAYS〉', image_path = '/react/images/performance/banner/concert.png', link_path = '/performances/1200', updated_at = SYS_EXTRACT_UTC(SYSTIMESTAMP)
WHERE banner_id = 1 AND image_path = '/react/images/performance/banner/midnight.svg' AND link_path = '/performances/3' AND status = 'PUBLISHED' AND EXISTS (SELECT 1 FROM performance WHERE performance_id = 1200 AND title LIKE '사이먼 도미닉 〈SIMON SAYS〉%');
UPDATE banner SET title = '풍월주', image_path = '/react/images/performance/banner/musical.png', link_path = '/performances/1100', updated_at = SYS_EXTRACT_UTC(SYSTIMESTAMP)
WHERE banner_id = 2 AND image_path = '/react/images/performance/banner/winter.svg' AND link_path = '/performances/4' AND status = 'PUBLISHED' AND EXISTS (SELECT 1 FROM performance WHERE performance_id = 1100 AND title LIKE '풍월주%');
UPDATE banner SET title = '헌토피아 헌트 슬로넴', image_path = '/react/images/performance/banner/exhibition.png', link_path = '/performances/1600', updated_at = SYS_EXTRACT_UTC(SYSTIMESTAMP)
WHERE banner_id = 3 AND image_path = '/react/images/performance/banner/picnic.svg' AND link_path = '/performances/5' AND status = 'PUBLISHED' AND EXISTS (SELECT 1 FROM performance WHERE performance_id = 1600 AND title LIKE '헌토피아 헌트 슬로넴%');
UPDATE banner SET status = 'ARCHIVED', updated_at = SYS_EXTRACT_UTC(SYSTIMESTAMP)
WHERE banner_id = 4 AND image_path = '/react/images/performance/banner/forest.svg' AND link_path = '/performances/6' AND status = 'PUBLISHED';
SELECT title, image_path, link_path, status FROM banner ORDER BY sort_order;
