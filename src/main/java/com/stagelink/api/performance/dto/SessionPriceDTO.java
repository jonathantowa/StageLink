package com.stagelink.api.performance.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class SessionPriceDTO {

    private String priceId;
    private String sessionId;
    private String gradeId;

    // seat_grade 테이블의 등급명을 결합하여 화면에 가격과 함께 표시한다.
    private String gradeName;

    private Long baseAmount;
}