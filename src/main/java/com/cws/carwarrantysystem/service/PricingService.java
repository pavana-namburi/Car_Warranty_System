package com.cws.carwarrantysystem.service;

import com.cws.carwarrantysystem.dto.request.WarrantyPricingRequest;
import com.cws.carwarrantysystem.dto.response.WarrantyPricingResponse;

public interface PricingService {

    WarrantyPricingResponse getWarrantyPricing(WarrantyPricingRequest request);
}
