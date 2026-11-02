package com.cws.carwarrantysystem.service;

import com.cws.carwarrantysystem.dto.request.WarrantyEligibilityRequest;
import com.cws.carwarrantysystem.dto.request.WarrantyPricingRequest;
import com.cws.carwarrantysystem.dto.response.WarrantyEligibilityResponse;
import com.cws.carwarrantysystem.dto.response.WarrantyPricingResponse;

public interface WarrantyPurchaseService {

    WarrantyEligibilityResponse checkWarrantyEligibility(WarrantyEligibilityRequest request);
}
