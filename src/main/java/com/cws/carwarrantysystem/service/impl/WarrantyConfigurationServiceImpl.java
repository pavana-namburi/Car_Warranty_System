package com.cws.carwarrantysystem.service.impl;

import com.cws.carwarrantysystem.dao.WarrantyConfigurationDao;
import com.cws.carwarrantysystem.dto.ExtendedWarrantyPlanDto;
import com.cws.carwarrantysystem.dto.VehicleTypeDto;
import com.cws.carwarrantysystem.dto.WarrantyTypeDto;
import com.cws.carwarrantysystem.entity.ExtendedWarrantyPlan;
import com.cws.carwarrantysystem.entity.VehicleType;
import com.cws.carwarrantysystem.entity.WarrantyType;
import com.cws.carwarrantysystem.service.WarrantyConfigurationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class WarrantyConfigurationServiceImpl implements WarrantyConfigurationService {

    @Autowired
    private WarrantyConfigurationDao warrantyConfigurationDao;

    @Override
    public List<VehicleTypeDto> getAllVehicleTypes(){

        List<VehicleType> vehicleTypes = warrantyConfigurationDao.getAllActiveVehicleTypes();
        List<VehicleTypeDto> vehicleTypeDtos = new ArrayList<>();

        for(VehicleType vehicleType:vehicleTypes){
            vehicleTypeDtos.add(toVehicleTypeDto(vehicleType));
        }

        return vehicleTypeDtos;
    }

    public VehicleTypeDto toVehicleTypeDto(VehicleType vehicleType){

        VehicleTypeDto vehicleTypeDto=new VehicleTypeDto();

        vehicleTypeDto.setId(vehicleType.getId());
        vehicleTypeDto.setName(vehicleType.getName());

        return vehicleTypeDto;
    }

    @Override
    public List<WarrantyTypeDto> getAllWarrantyTypes(){

        List<WarrantyType> warrantyTypes = warrantyConfigurationDao.getAllActiveWarrantyTypes();
        List<WarrantyTypeDto> warrantyTypeDtos = new ArrayList<>();

        for(WarrantyType warrantyType : warrantyTypes){
            warrantyTypeDtos.add(toWarrantyTypeDto(warrantyType));
        }

        return warrantyTypeDtos;
    }

    private WarrantyTypeDto toWarrantyTypeDto(WarrantyType warrantyType){

        WarrantyTypeDto warrantyTypeDto = new WarrantyTypeDto();

        warrantyTypeDto.setId(warrantyType.getId());
        warrantyTypeDto.setName(warrantyType.getName());
        warrantyTypeDto.setPriceMultiplier(warrantyType.getPriceMultiplier());
        warrantyTypeDto.setCoverageDescription(warrantyType.getCoverageDescription());
        warrantyTypeDto.setIsActive(warrantyType.getIsActive());

        return warrantyTypeDto;
    }

    @Override
    public List<ExtendedWarrantyPlanDto> getAllExtendedWarrantyPlans(){

        List<ExtendedWarrantyPlan> extendedWarrantyPlans = warrantyConfigurationDao.getAllActiveExtendedWarrantyPlans();
        List<ExtendedWarrantyPlanDto> extendedWarrantyPlanDtos = new ArrayList<>();

        for(ExtendedWarrantyPlan extendedWarrantyPlan : extendedWarrantyPlans){
            extendedWarrantyPlanDtos.add(toExtendedWarrantyPlanDto(extendedWarrantyPlan));
        }

        return extendedWarrantyPlanDtos;
    }

    private ExtendedWarrantyPlanDto toExtendedWarrantyPlanDto(ExtendedWarrantyPlan extendedWarrantyPlan){

        ExtendedWarrantyPlanDto extendedWarrantyPlanDto = new ExtendedWarrantyPlanDto();

        extendedWarrantyPlanDto.setId(extendedWarrantyPlan.getId());
        extendedWarrantyPlanDto.setName(extendedWarrantyPlan.getName());
        extendedWarrantyPlanDto.setEffectiveFrom(extendedWarrantyPlan.getEffectiveFrom());
        extendedWarrantyPlanDto.setEffectiveTo(extendedWarrantyPlan.getEffectiveTo());
        extendedWarrantyPlanDto.setWarrantyMonths(extendedWarrantyPlan.getWarrantyMonths());
        extendedWarrantyPlanDto.setWarrantyKm(extendedWarrantyPlan.getWarrantyKm());
        extendedWarrantyPlanDto.setBasePrice(extendedWarrantyPlan.getBasePrice());
        extendedWarrantyPlanDto.setIsActive(extendedWarrantyPlan.getIsActive());

        return extendedWarrantyPlanDto;
    }

    @Override
    public ExtendedWarrantyPlanDto getExtendedWarrantyPlanById(Integer warrantyId){

        ExtendedWarrantyPlan extendedWarrantyPlan = warrantyConfigurationDao.getExtendedWarrantyPlanById(warrantyId);

        if(extendedWarrantyPlan == null)
            return null;

        return toExtendedWarrantyPlanDto(extendedWarrantyPlan);
    }

    @Override
    public WarrantyTypeDto getWarrantyTypeById(Integer id){

        if(id == null || id<=0 )
            return null;

        WarrantyType warrantyType = warrantyConfigurationDao.getWarrantyTypeById(id);

        if(warrantyType == null)
            throw new RuntimeException("No warranty type exists with this id!!");

        return toWarrantyTypeDto(warrantyType);
    }

}
