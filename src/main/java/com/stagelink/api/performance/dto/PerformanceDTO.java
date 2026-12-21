package com.stagelink.api.performance.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class PerformanceDTO {

    private String performanceId;
    private String organizerId;
    private String categoryId;
    private String categoryCode;
    private String categoryName;
    private String slug;
    private String title;
    private String subtitle;
    private String castDescription;
    private String posterPath;
    private String description;
    private String status;
    private Integer runningMinutes;
    private Integer intermissionMinutes;
    private Integer minAgeMonths;
    private VenueDTO venue;
    private List<PerformanceSessionDTO> sessions;
    private boolean sameDayFree;
    private List<Fee> cancellationFees;
    private Integer transferLimit;

    public record Fee(Integer min, Integer max, java.math.BigDecimal rate, Long fixed) {}
}
