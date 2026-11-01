package com.cws.carwarrantysystem.controller;

import com.cws.carwarrantysystem.dto.ExtendedWarrantyPlanDto;
import com.cws.carwarrantysystem.dto.VehicleTypeDto;
import com.cws.carwarrantysystem.dto.WarrantyTypeDto;
import com.cws.carwarrantysystem.service.WarrantyConfigurationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/warrantyconfiguration")
public class WarrantyConfigurationController {

    @Autowired
    private WarrantyConfigurationService warrantyConfigurationService;

    @GetMapping("/getallvehicles")
    public ResponseEntity<List<VehicleTypeDto>> getAllVehicleTypes(){

        List<VehicleTypeDto> vehicleTypes = warrantyConfigurationService.getAllVehicleTypes();

        return new ResponseEntity<>(vehicleTypes, HttpStatus.OK);
    }

    @GetMapping("/getallwarrantytypes")
    public ResponseEntity<List<WarrantyTypeDto>> getAllWarrantyTypes(){

        List<WarrantyTypeDto> warrantyTypeDtos = warrantyConfigurationService.getAllWarrantyTypes();

        return new ResponseEntity<>(warrantyTypeDtos,HttpStatus.OK);
    }

    @GetMapping("/getallExtendedWarrantyTypes")
    public ResponseEntity<List<ExtendedWarrantyPlanDto>> getAllExtendedWarrantyPlans(){

        List<ExtendedWarrantyPlanDto> extendedWarrantyPlanDtos = warrantyConfigurationService.getAllExtendedWarrantyPlans();

        return new ResponseEntity<>(extendedWarrantyPlanDtos,HttpStatus.OK);
    }

    @GetMapping("/extendedwarrantytype/{warrantyId}")
    public ResponseEntity<Object> getExtendedWarrantyPlanById(@PathVariable Integer warrantyId){

        if(warrantyId == null || warrantyId <= 0)
            return new ResponseEntity<>("id must be not null and valid!",HttpStatus.BAD_REQUEST);

        ExtendedWarrantyPlanDto extendedWarrantyPlanDto = warrantyConfigurationService.getExtendedWarrantyPlanById(warrantyId);

        if(extendedWarrantyPlanDto == null)
            return new ResponseEntity<>("No extended warranty plan exists with this id!",HttpStatus.NOT_FOUND);

        return new ResponseEntity<>(extendedWarrantyPlanDto,HttpStatus.OK);
    }

}
