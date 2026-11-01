package com.cws.carwarrantysystem.dao;

import com.cws.carwarrantysystem.entity.VehicleBasicWarranty;
import com.cws.carwarrantysystem.entity.VehicleDetails;

public interface VehicleDao {

    Boolean vehicleDetailsExistByRegNum(String num);

    VehicleDetails saveVehicleDetails(VehicleDetails vehicleDetails);

    VehicleBasicWarranty saveVehicleBasicWarranty(VehicleBasicWarranty vehicleBasicWarranty);

    VehicleDetails getVehicleDetailsById(Integer id);
}
