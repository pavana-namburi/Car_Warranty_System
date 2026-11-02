package com.cws.carwarrantysystem.controller;

import com.cws.carwarrantysystem.dto.EligibleWarrantiesDto;
import com.cws.carwarrantysystem.dto.VehicleBasicWarrantyDto;
import com.cws.carwarrantysystem.dto.request.VehicleDetailsRequest;
import com.cws.carwarrantysystem.dto.response.BasicWarrantyStatusResponse;
import com.cws.carwarrantysystem.dto.response.VehicleDetailsResponse;
import com.cws.carwarrantysystem.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/vehicle")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    @PostMapping("/addvehicledetails")
    public ResponseEntity<Object> addVehicleDetails(@RequestBody VehicleDetailsRequest vehicleDetailsRequest){

        if(vehicleDetailsRequest.getCustomerName() == null ||
            vehicleDetailsRequest.getPurchaseDate() == null ||
            vehicleDetailsRequest.getCurrentKm() == null ||
            vehicleDetailsRequest.getVehicleTypeId() == null)
            return new ResponseEntity<>("Required details cant be null!!",
                    HttpStatus.BAD_REQUEST);

        VehicleDetailsResponse vehicleDetailsResponse =  vehicleService.addVehicleDetails(vehicleDetailsRequest);

        return new ResponseEntity<>(vehicleDetailsResponse,HttpStatus.CREATED);

    }

    @GetMapping("/getvehicledetails/{id}")
    public ResponseEntity<Object> getVehicleDetails(@PathVariable Long id){

        if(id==null)
            return new ResponseEntity<>("id cannot be null!!", HttpStatus.BAD_REQUEST);

        VehicleDetailsResponse vehicleDetailsResponse = vehicleService.getVehicleDetailsById(id);

        if(vehicleDetailsResponse == null)
            return new ResponseEntity<>("No vehicle details with this id found!",HttpStatus.NOT_FOUND);

        return new ResponseEntity<>(vehicleDetailsResponse,HttpStatus.OK);
    }

    @PatchMapping("/updateodometerreading/{id}/{reading}")
    public ResponseEntity<Object> updateOdometerReading(@PathVariable Long id , @PathVariable Integer reading){

        if(id == null || reading == null || id<0 || reading<0)
            return new ResponseEntity<>("id and reading cannot be null or less than 0!! ",HttpStatus.BAD_REQUEST);

        VehicleDetailsResponse vehicleDetailsResponse = vehicleService.updateOdometerReading(id,reading);

        return new ResponseEntity<>(vehicleDetailsResponse , HttpStatus.CREATED);
    }

    @GetMapping("/getbasicwarranty/{id}")
    public ResponseEntity<Object> getVehicleBasicWarranty(@PathVariable Long id){

        if(id==null || id<=0)
            return new ResponseEntity<>("vehicle id cannot be null or invalid value!!",HttpStatus.BAD_REQUEST);

        VehicleBasicWarrantyDto vehicleBasicWarrantyDto = vehicleService.getVehicleBasicWarranty(id);

        if(vehicleBasicWarrantyDto == null)
            return new ResponseEntity<>(
                    "there is no Basic Warranty record for this vehicle as it is used vehicle!!",
                    HttpStatus.NOT_FOUND);

        return new ResponseEntity<>(vehicleBasicWarrantyDto , HttpStatus.OK);
    }

    @GetMapping("/getbasicwarrantystatus/{id}")
    public ResponseEntity<Object> getBasicWarrantyStatus(@PathVariable Long id){

        if(id==null || id<=0)
            return new ResponseEntity<>("vehicle id cannot be null!! or invalid value ",HttpStatus.BAD_REQUEST);

        BasicWarrantyStatusResponse basicWarrantyStatusResponse = vehicleService.getBasicWarrantyStatus(id);

        if(basicWarrantyStatusResponse == null)
            return new ResponseEntity<>("no basic warranty found! it is used car!!",HttpStatus.NOT_FOUND);

        return new ResponseEntity<>(basicWarrantyStatusResponse , HttpStatus.OK);
    }

    @GetMapping("/extended-warranties/plans/{vehicleId}")
    public ResponseEntity<Object> getEligibleWarrantiesById(@PathVariable Long vehicleId){

        if(vehicleId==null || vehicleId<=0)
            return new ResponseEntity<>("vehicle id cannot be null!! or invalid value ",HttpStatus.BAD_REQUEST);

        EligibleWarrantiesDto warrantiesDto = vehicleService.getEligibleWarrantiesById(vehicleId);

        return new ResponseEntity<>(warrantiesDto,HttpStatus.OK);
    }

}
