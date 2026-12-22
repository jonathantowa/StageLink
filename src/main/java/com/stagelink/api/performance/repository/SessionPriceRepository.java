package com.stagelink.api.performance.repository;

import com.stagelink.api.performance.entity.SessionPrice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SessionPriceRepository extends JpaRepository<SessionPrice, Long> {

    // 회차별 좌석 등급 및 기본 판매가격 조회
    // 사용 기능: PerformanceService.selectSessionPriceList(), ReservationService.selectSessionSeatList()
    // session_price 테이블에서 session_id가 일치하는 가격 정보를 grade_id 오름차순으로 조회한다.
    List<SessionPrice> findBySessionIdOrderByGradeIdAsc(Long sessionId);

    // 공연 목록에서 표시할 회차별 기본가를 일괄 조회한다.
    List<SessionPrice> findBySessionIdIn(List<Long> sessionIds);

    @org.springframework.data.jpa.repository.Modifying(flushAutomatically = true)
    @org.springframework.data.jpa.repository.Query("delete from SessionPrice r where r.sessionId = ?1")
    void deleteBySessionId(Long sessionId);
}
