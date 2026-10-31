package com.cws.carwarrantysystem.dao;

import com.cws.carwarrantysystem.entity.VehicleType;

import java.util.List;

public interface WarrantyConfigurationDao {

    List<VehicleType> getAllActiveVehicles();
}
