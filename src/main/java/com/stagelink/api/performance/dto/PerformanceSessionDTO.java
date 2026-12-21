package com.stagelink.api.performance.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PerformanceSessionDTO {

    private String sessionId;
    private String performanceId;
    private String startsAt;
    private String endsAt;
    private String bookingOpensAt;
    private String bookingClosesAt;
    private String cancelClosesAt;
    private String status;
    private Integer maxTicketsPerMember;
    private Long minBaseAmount;
}
