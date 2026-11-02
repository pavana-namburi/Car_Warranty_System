package com.cws.carwarrantysystem.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@NoArgsConstructor
@Getter
@Setter
@ToString
public class WarrantyTypeDto {

    private Integer id;
    private String name;
    private Double priceMultiplier;
    private String coverageDescription;
    private Boolean isActive;

}
