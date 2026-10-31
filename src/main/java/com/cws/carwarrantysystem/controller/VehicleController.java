package com.cws.carwarrantysystem.controller;

import com.cws.carwarrantysystem.dto.request.VehicleDetailsRequest;
import com.cws.carwarrantysystem.dto.response.VehicleDetailsResponse;
import com.cws.carwarrantysystem.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vehicle")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    @PostMapping("/addVehicleDetails")
    public ResponseEntity<Object> addVehicleDetails(@RequestBody VehicleDetailsRequest vehicleDetailsRequest){

        if(vehicleDetailsRequest.getCustomerName() == null ||
            vehicleDetailsRequest.getPurchaseDate() == null ||
            vehicleDetailsRequest.getCurrentKm() == null ||
            vehicleDetailsRequest.getVehicleTypeId() == null)
            return new ResponseEntity<>("Required details cant be null!!",
                    HttpStatus.BAD_REQUEST);

        VehicleDetailsResponse vehicleDetailsResponse =  vehicleService.addVehicleDetails(vehicleDetailsRequest);

        return new ResponseEntity<>(vehicleDetailsResponse,HttpStatus.OK);

    }

}
