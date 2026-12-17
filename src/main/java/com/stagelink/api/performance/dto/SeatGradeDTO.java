package com.stagelink.api.performance.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class SeatGradeDTO {

    private String gradeId;
    private String performanceId;
    private String gradeName;
    private Integer sortOrder;
    private String status;
}