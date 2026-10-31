package com.cws.carwarrantysystem.controller;

import com.cws.carwarrantysystem.dto.VehicleTypeDto;
import com.cws.carwarrantysystem.service.VehicleService;
import com.cws.carwarrantysystem.service.WarrantyConfigurationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/warrantyconfiguration")
public class WarrantyConfigurationController {

    @Autowired
    private WarrantyConfigurationService warrantyConfigurationService;

    public ResponseEntity<List<VehicleTypeDto>> getAllVehicle(){

        List<VehicleTypeDto> vehicleTypes = warrantyConfigurationService.getAllVehicles();

        return new ResponseEntity<>(vehicleTypes, HttpStatus.OK);
    }
}
