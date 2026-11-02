package com.cws.carwarrantysystem.service;

import com.cws.carwarrantysystem.dto.request.WarrantyEligibilityRequest;
import com.cws.carwarrantysystem.dto.response.WarrantyEligibilityResponse;

public interface WarrantyPurchaseService {

    WarrantyEligibilityResponse checkWarrantyEligibility(WarrantyEligibilityRequest request);
}
