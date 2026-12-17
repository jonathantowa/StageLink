package com.stagelink.api.reservation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.util.List;

// 회원이 선택한 회차별 판매 좌석의 선점 요청 정보를 전달한다.
// 연동 대상 화면: 예매 좌석 선택 페이지
// 회원 정보는 요청 데이터로 받지 않고 Principal을 통해 확인한다.
// 좌석 상태, 예매 가능 여부 및 판매가격은 Service에서 서버 데이터를 기준으로 검증한다.
@Getter
@Setter
@NoArgsConstructor
public class SeatHoldRequestDTO {

    // session_seat 테이블의 session_seat_id 문자열 목록
    // 물리적 좌석 ID, 좌석 표시명 및 preview- 접두사가 포함된 임시 ID는 허용하지 않는다.
    // DB의 회차별 최대 예매 수량에 따라 요청당 1~2매로 제한한다.
    // 중복 ID, 동일 회차 여부 및 회원별 누적 예매 한도는 Service에서 추가 검증한다.
    @NotNull
    @Size(min = 1, max = 2)
    private List<@NotBlank @Pattern(regexp = "[1-9][0-9]{0,17}") String> sessionSeatIds;

    // 동일 좌석 선점 요청을 식별하는 멱등성 키
    // 네트워크 재시도 또는 중복 요청으로 동일 예매 주문이 생성되는 것을 방지한다.
    // Service에서 회원 ID와 멱등성 키를 함께 사용하여 기존 주문을 확인한다.
    @NotBlank
    @Size(max = 100)
    private String idempotencyKey;
}