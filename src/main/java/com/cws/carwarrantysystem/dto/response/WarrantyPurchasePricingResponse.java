package com.cws.carwarrantysystem.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class WarrantyPurchasePricingResponse {

    private Long id;
    private double basePrice;
    private double coverageMultiplier;
    private double coveragePrice;
    private Integer surchargeRuleId;
    private double surchargePercentage;
    private double surchargeAmount;
    private double finalPrice;
    private double taxAmount;
    private double totalAmount;
}
