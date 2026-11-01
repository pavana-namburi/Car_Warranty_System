package com.cws.carwarrantysystem.service;

import com.cws.carwarrantysystem.dto.EligibleWarrantiesDto;
import com.cws.carwarrantysystem.dto.VehicleBasicWarrantyDto;
import com.cws.carwarrantysystem.dto.request.VehicleDetailsRequest;
import com.cws.carwarrantysystem.dto.response.BasicWarrantyStatusResponse;
import com.cws.carwarrantysystem.dto.response.VehicleDetailsResponse;

public interface VehicleService {

    VehicleDetailsResponse addVehicleDetails(VehicleDetailsRequest vehicleDetailsRequest);

    VehicleDetailsResponse getVehicleDetailsById(Long id);

    VehicleDetailsResponse updateOdometerReading(Long id,Integer reading);

    VehicleBasicWarrantyDto getVehicleBasicWarranty(Long id);

    BasicWarrantyStatusResponse getBasicWarrantyStatus(Long id);

    EligibleWarrantiesDto getEligibleWarrantiesById(Long id);
}
