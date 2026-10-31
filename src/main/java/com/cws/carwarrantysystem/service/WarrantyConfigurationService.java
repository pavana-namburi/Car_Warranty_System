package com.cws.carwarrantysystem.service;

import com.cws.carwarrantysystem.dto.ExtendedWarrantyPlanDto;
import com.cws.carwarrantysystem.dto.VehicleTypeDto;
import com.cws.carwarrantysystem.dto.WarrantyTypeDto;

import java.util.List;

public interface WarrantyConfigurationService {

    List<VehicleTypeDto> getAllVehicleTypes();

    List<WarrantyTypeDto> getAllWarrantyTypes();

    List<ExtendedWarrantyPlanDto> getAllExtendedWarrantyPlans();
}
