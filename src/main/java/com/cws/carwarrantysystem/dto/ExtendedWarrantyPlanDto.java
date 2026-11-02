package com.cws.carwarrantysystem.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@NoArgsConstructor
@Getter
@Setter
@ToString
public class ExtendedWarrantyPlanDto {

    private Integer id;
    private String name;
    private Integer warrantyMonths;
    private Integer warrantyKm;
    private Double basePrice;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private Boolean isActive;
}
