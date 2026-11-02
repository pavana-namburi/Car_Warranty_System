package com.cws.carwarrantysystem.service.impl;

import com.cws.carwarrantysystem.dto.request.WarrantyEligibilityRequest;
import com.cws.carwarrantysystem.dto.request.WarrantyPricingRequest;
import com.cws.carwarrantysystem.dto.response.WarrantyEligibilityResponse;
import com.cws.carwarrantysystem.dto.response.WarrantyPricingResponse;
import com.cws.carwarrantysystem.service.PricingService;
import com.cws.carwarrantysystem.service.WarrantyPurchaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PricingServiceImpl implements PricingService {

    @Autowired
    private WarrantyPurchaseService warrantyPurchaseService;

    @Override
    @Transactional
    public WarrantyPricingResponse getWarrantyPricing(WarrantyPricingRequest request){

        WarrantyEligibilityRequest eligibilityRequest = new WarrantyEligibilityRequest();

        eligibilityRequest.setWarrantyTypeId(request.getWarrantyTypeId());
        eligibilityRequest.setExtendedWarrantyPlanId(request.getPlanId());
        eligibilityRequest.setVehicleId(request.getVehicleId());
        eligibilityRequest.setCurrentKm(request.getCurrentKm());

        WarrantyEligibilityResponse eligibilityResponse =
                warrantyPurchaseService.checkWarrantyEligibility(eligibilityRequest);

        if(!eligibilityResponse.getEligible())
            throw new RuntimeException("Vehicle not eligible for Warranty Plan!!");

        Double basePrice = eligibilityResponse.getExtendedWarrantyPlanDto().getBasePrice();
        Double multiplier = eligibilityResponse.getWarrantyTypeDto().getPriceMultiplier();
        Double surchargePercentage = eligibilityResponse.getSurchargePercentage();

        double coveragePrice = basePrice * multiplier;

        double surchargeAmount =
                coveragePrice * (surchargePercentage / 100);

        Double finalPrice = coveragePrice + surchargeAmount;

        WarrantyPricingResponse response = new WarrantyPricingResponse();

        response.setFinalPrice(finalPrice);
        response.setCoverageType(eligibilityResponse.getWarrantyTypeDto().getName());
        response.setVehicleId(request.getVehicleId());
        response.setDurationMonths(eligibilityResponse.getExtendedWarrantyPlanDto().getWarrantyMonths());
        response.setSurchargePercentage(eligibilityResponse.getSurchargePercentage());
        response.setPlanName(eligibilityResponse.getExtendedWarrantyPlanDto().getName());
        response.setSurchargeAmount(surchargeAmount);
        response.setSurchargeType(eligibilityResponse.getSurchargeType());
        response.setPlanId(eligibilityResponse.getExtendedWarrantyPlanDto().getId());
        response.setVehicleType(eligibilityResponse.getVehicleTypeDto().getName());

        response.setTaxAmount(0.0);
        response.setTotalAmount(response.getFinalPrice() + response.getTaxAmount());

        return response;
    }
}
