package com.cws.carwarrantysystem.controller;

import com.cws.carwarrantysystem.dto.request.WarrantyEligibilityRequest;
import com.cws.carwarrantysystem.dto.request.WarrantyPricingRequest;
import com.cws.carwarrantysystem.dto.request.WarrantyPurchaseRequest;
import com.cws.carwarrantysystem.dto.response.WarrantyEligibilityResponse;
import com.cws.carwarrantysystem.dto.response.WarrantyPricingResponse;
import com.cws.carwarrantysystem.dto.response.WarrantyPurchaseResponse;
import com.cws.carwarrantysystem.service.WarrantyPurchaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/warrantypurchase")
public class WarrantyPurchaseController {

    @Autowired
    private WarrantyPurchaseService warrantyPurchaseService;

    @PostMapping("/eligibility/check")
    public ResponseEntity<Object> checkWarrantyEligibility(@RequestBody WarrantyEligibilityRequest request){

        if(request.getExtendedWarrantyPlanId() == null ||
            request.getVehicleId() == null ||
            request.getWarrantyTypeId() == null ||
                request.getExtendedWarrantyPlanId() <= 0||
                request.getVehicleId() <=0  ||
                request.getWarrantyTypeId() <=0){

            return new ResponseEntity<>("Id's cannot be null or less than 0 ", HttpStatus.BAD_REQUEST);
        }

        WarrantyEligibilityResponse warrantyEligibilityResponse =
                warrantyPurchaseService.checkWarrantyEligibility(request);

        return new ResponseEntity<>(warrantyEligibilityResponse,HttpStatus.CREATED);
    }

    @PostMapping("/getpricingdetails")
    public ResponseEntity<Object> getWarrantyPricing(@RequestBody WarrantyPricingRequest request){

        if(request.getPlanId() == null ||
                request.getVehicleId() == null ||
                request.getWarrantyTypeId() == null ||
                request.getPlanId() <= 0||
                request.getVehicleId() <=0  ||
                request.getWarrantyTypeId() <=0 ||
                request.getCurrentKm() == null ||
                request.getCurrentKm()<0){

            return new ResponseEntity<>("Id's cannot be null or less than 0 ", HttpStatus.BAD_REQUEST);
        }

        WarrantyPricingResponse response = warrantyPurchaseService.getWarrantyPricing(request);

        return new ResponseEntity<>(response,HttpStatus.OK);
    }

    @PostMapping("/purchasewarranty")
    public ResponseEntity<Object> purchaseWarranty(@RequestBody WarrantyPurchaseRequest request){

        if (request.getVehicleId() == null || request.getVehicleId() < 0 ||
                request.getPlanId() == null || request.getPlanId() < 0 ||
                request.getWarrantyTypeId() == null || request.getWarrantyTypeId() < 0 ||
                request.getCurrentKm() == null || request.getCurrentKm() < 0 ||
                request.getCustomerConsent() == null) {

            return new ResponseEntity<>(
                    "All numerical fields must be valid and consent is required!" , HttpStatus.BAD_REQUEST);
        }

        WarrantyPurchaseResponse response = warrantyPurchaseService.purchaseWarranty(request);

        return new ResponseEntity<>(response,HttpStatus.CREATED);
    }

}
