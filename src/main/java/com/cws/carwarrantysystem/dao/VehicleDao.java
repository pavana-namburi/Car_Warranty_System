package com.cws.carwarrantysystem.dao;

import com.cws.carwarrantysystem.entity.VehicleBasicWarranty;
import com.cws.carwarrantysystem.entity.VehicleDetails;
import com.cws.carwarrantysystem.entity.VehicleType;

import java.util.List;

public interface VehicleDao {

    Boolean vehicleDetailsExistByRegNum(String num);

    VehicleDetails saveVehicleDetails(VehicleDetails vehicleDetails);

    VehicleBasicWarranty saveVehicleBasicWarranty(VehicleBasicWarranty vehicleBasicWarranty);
}
