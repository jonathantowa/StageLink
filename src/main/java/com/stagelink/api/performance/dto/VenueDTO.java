package com.stagelink.api.performance.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class VenueDTO {

    private String venueId;
    private String venueName;
    private String regionCode;
    private String address;
    private String contactPhone;
    private String description;
}