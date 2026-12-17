package com.stagelink.api.performance.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class SeatDTO {

    private String seatId;
    private String venueId;
    private String floorLabel;
    private String sectionName;
    private String rowLabel;
    private String seatNumber;
    private String status;
}