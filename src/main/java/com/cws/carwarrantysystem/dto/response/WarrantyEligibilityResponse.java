package com.cws.carwarrantysystem.dto.response;

import com.cws.carwarrantysystem.dto.ExtendedWarrantyPlanDto;
import com.cws.carwarrantysystem.dto.VehicleTypeDto;
import com.cws.carwarrantysystem.dto.WarrantyTypeDto;
import com.cws.carwarrantysystem.enums.RuleType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class WarrantyEligibilityResponse {

    private Boolean eligible;
    private VehicleTypeDto vehicleTypeDto;
    private String basicWarrantyStatus;
    private Long vehicleAgeMonths;
    private Integer currentKm;
    private RuleType surchargeType;
    private Double surchargePercentage;
    private ExtendedWarrantyPlanDto extendedWarrantyPlanDto;
    private WarrantyTypeDto warrantyTypeDto;
    private String message;
    private Integer surchargeId;
}
