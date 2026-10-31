package com.cws.carwarrantysystem.service.impl;

import com.cws.carwarrantysystem.dao.WarrantyConfigurationDao;
import com.cws.carwarrantysystem.dto.VehicleTypeDto;
import com.cws.carwarrantysystem.entity.VehicleType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class WarrantyConfigurationServiceImpl {

    @Autowired
    private WarrantyConfigurationDao warrantyConfigurationDao;

    public List<VehicleTypeDto> getAllVehicles(){

        List<VehicleType> vehicleTypes = warrantyConfigurationDao.getAllActiveVehicles();
        List<VehicleTypeDto> vehicleTypeDtos = new ArrayList<>();

        for(VehicleType vehicleType:vehicleTypes){
            vehicleTypeDtos.add(toVehicleTypeDto(vehicleType));
        }

        return vehicleTypeDtos;
    }

    private VehicleTypeDto toVehicleTypeDto(VehicleType vehicleType){

        VehicleTypeDto vehicleTypeDto=new VehicleTypeDto();

        vehicleTypeDto.setId(vehicleType.getId());
        vehicleTypeDto.setName(vehicleType.getName());

        return vehicleTypeDto;
    }
}
