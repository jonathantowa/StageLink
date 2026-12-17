package com.stagelink.api.cancellation.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// cancellation_policy 테이블의 공연별 취소 정책 정보를 전달한다.
// 예매 당시 적용된 정책과 현재 적용 가능한 정책을 구분하는 데 사용한다.
// 연동 대상 화면: 예매 안내, 취소 정책 안내 및 예매 취소 페이지
@Getter
@Setter
@NoArgsConstructor
public class CancellationPolicyDTO {

    // DB 식별자는 문자열로 전달한다.
    private String policyId;
    private String performanceId;

    // 동일 공연의 취소 정책 버전
    private Integer policyVersion;

    // 예매 당일 무료 취소 적용 여부(Y/N)
    private String sameDayFree;

    // 취소 정책의 효력 발생 시각
    private LocalDateTime effectiveFrom;

    // 취소 정책의 활성 및 사용 종료 상태
    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}