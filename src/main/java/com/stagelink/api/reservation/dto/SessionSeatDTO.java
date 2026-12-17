package com.stagelink.api.reservation.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class SessionSeatDTO {

    private String sessionSeatId;
    private String sessionId;
    private String seatId;
    private String gradeId;

    // seat 테이블에서 조회한 물리적 좌석 위치 정보
    private String floorLabel;
    private String sectionName;
    private String rowLabel;
    private String seatNumber;

    // seat_grade 테이블에서 조회한 좌석 등급명
    private String gradeName;

    // session_price 테이블에서 조회한 회차별 기본 판매가격
    private Long baseAmount;

    // session_seat 테이블의 회차별 좌석 판매 상태
    private String status;

    // DB에 존재하지 않는 계산 필드로 Service에서 예매 가능 여부를 판단한다.
    // 회차 상태, 예매 기간, 물리적 좌석 상태, 등급 상태 및 판매 상태를 종합한 결과이다.
    // 실제 좌석 확보 여부는 선점 요청 시 서버에서 다시 검증한다.
    private boolean bookable;
}