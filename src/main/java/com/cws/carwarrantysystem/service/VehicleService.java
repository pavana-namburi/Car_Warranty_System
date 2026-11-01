package com.cws.carwarrantysystem.service;

import com.cws.carwarrantysystem.dto.request.VehicleDetailsRequest;
import com.cws.carwarrantysystem.dto.response.VehicleDetailsResponse;

public interface VehicleService {

    VehicleDetailsResponse addVehicleDetails(VehicleDetailsRequest vehicleDetailsRequest);

    VehicleDetailsResponse getVehicleDetailsById(Integer id);

    VehicleDetailsResponse updateOdometerReading(Integer id,Integer reading);
}
