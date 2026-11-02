package com.cws.carwarrantysystem.service;

import com.cws.carwarrantysystem.dto.request.WarrantyEligibilityRequest;
import com.cws.carwarrantysystem.dto.request.WarrantyPricingRequest;
import com.cws.carwarrantysystem.dto.request.WarrantyPurchaseRequest;
import com.cws.carwarrantysystem.dto.response.WarrantyEligibilityResponse;
import com.cws.carwarrantysystem.dto.response.WarrantyPricingResponse;
import com.cws.carwarrantysystem.dto.response.WarrantyPurchaseResponse;

public interface WarrantyPurchaseService {

    WarrantyEligibilityResponse checkWarrantyEligibility(WarrantyEligibilityRequest request);

    WarrantyPricingResponse getWarrantyPricing(WarrantyPricingRequest request);

    WarrantyPurchaseResponse purchaseWarranty(WarrantyPurchaseRequest request);
}
