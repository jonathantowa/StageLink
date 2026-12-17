package com.stagelink.api.performance.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CategoryDTO {

    private String categoryId;
    private String categoryCode;
    private String categoryName;
    private Integer sortOrder;
    private String status;
}