package com.cws.carwarrantysystem.dao;

import com.cws.carwarrantysystem.entity.BasicWarranty;
import com.cws.carwarrantysystem.entity.ExtendedWarrantyPlan;
import com.cws.carwarrantysystem.entity.VehicleType;
import com.cws.carwarrantysystem.entity.WarrantyType;

import java.util.List;

public interface WarrantyConfigurationDao {

    List<VehicleType> getAllActiveVehicleTypes();

    List<WarrantyType> getAllActiveWarrantyTypes();

    List<ExtendedWarrantyPlan> getAllActiveExtendedWarrantyPlans();

    VehicleType findVehicleTypeById(Integer id);

    BasicWarranty getBasicWarrantyById(Integer id);

    ExtendedWarrantyPlan getExtendedWarrantyPlanById(Integer warrantyId);

    WarrantyType getWarrantyTypeById(Integer id);
}
