package com.cws.carwarrantysystem.dto.response;

import com.cws.carwarrantysystem.enums.RuleType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class WarrantyPricingResponse {

    private Long vehicleId;
    private String vehicleType;
    private Integer planId;
    private String planName;
    private String coverageType;
    private Integer durationMonths;
    private RuleType surchargeType;
    private Double surchargePercentage;
    private Double surchargeAmount;
    private Double finalPrice;
    private Double taxAmount;
    private Double totalAmount;
    private Double coveragePrice;
}
