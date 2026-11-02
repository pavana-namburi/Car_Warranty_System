package com.cws.carwarrantysystem.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class WarrantyEligibilityRequest {

    private Long vehicleId;
    private Integer extendedWarrantyPlanId;
    private Integer warrantyTypeId;
    private LocalDate purchaseDate;
    private Integer currentKm;

}
