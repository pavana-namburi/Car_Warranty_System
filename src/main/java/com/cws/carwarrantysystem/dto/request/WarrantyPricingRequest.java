package com.cws.carwarrantysystem.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class WarrantyPricingRequest {

    private Long vehicleId;
    private Integer planId;
    private Integer warrantyTypeId;
    private Integer currentKm;
    private LocalDate calculationDate;
}
