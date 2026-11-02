package com.cws.carwarrantysystem.service.impl;

import com.cws.carwarrantysystem.dao.WarrantyPurchaseDao;
import com.cws.carwarrantysystem.dto.ExtendedWarrantyPlanDto;
import com.cws.carwarrantysystem.dto.VehicleTypeDto;
import com.cws.carwarrantysystem.dto.WarrantyTypeDto;
import com.cws.carwarrantysystem.dto.request.WarrantyEligibilityRequest;
import com.cws.carwarrantysystem.dto.response.BasicWarrantyStatusResponse;
import com.cws.carwarrantysystem.dto.response.VehicleDetailsResponse;
import com.cws.carwarrantysystem.dto.response.WarrantyEligibilityResponse;
import com.cws.carwarrantysystem.entity.*;
import com.cws.carwarrantysystem.enums.RuleType;
import com.cws.carwarrantysystem.service.VehicleService;
import com.cws.carwarrantysystem.service.WarrantyConfigurationService;
import com.cws.carwarrantysystem.service.WarrantyPurchaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class WarrantyPurchaseServiceImpl implements WarrantyPurchaseService {

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private WarrantyPurchaseDao warrantyPurchaseDao;

    @Autowired
    private WarrantyConfigurationService warrantyConfigurationService;

    @Override
    @Transactional
    public WarrantyEligibilityResponse checkWarrantyEligibility(WarrantyEligibilityRequest request){

        VehicleDetailsResponse vehicleDetails = vehicleService.getVehicleDetailsById(request.getVehicleId());

        if(vehicleDetails == null)
            throw new RuntimeException("Vehicle with this id doesnt exist!!");

        vehicleService.updateOdometerReading(request.getVehicleId(), request.getCurrentKm());

        vehicleDetails = vehicleService.getVehicleDetailsById(request.getVehicleId());

        ExtendedWarrantyPlanDto extendedWarrantyPlanDto =
                warrantyConfigurationService.getExtendedWarrantyPlanById(request.getExtendedWarrantyPlanId());

        if(extendedWarrantyPlanDto == null || !extendedWarrantyPlanDto.getIsActive())
            throw new RuntimeException("ExtendedWarrantyPlan is not Active currently!!");

        WarrantyTypeDto warrantyTypeDto = warrantyConfigurationService.getWarrantyTypeById(
                request.getWarrantyTypeId());

        if(warrantyTypeDto == null || !warrantyTypeDto.getIsActive())
            throw new RuntimeException("Warranty type is not Active currently!!");

        VehicleTypeDto vehicleTypeDto =vehicleDetails.getVehicleTypeDto();

        WarrantyPlanEligibility eligibility =
                warrantyPurchaseDao.getWarrantyPlanEligibility(vehicleTypeDto.getId(),
                                                                warrantyTypeDto.getId(),
                                                                extendedWarrantyPlanDto.getId());


        WarrantyEligibilityResponse response = new WarrantyEligibilityResponse();

        response.setVehicleTypeDto(vehicleTypeDto);

        Long months = ChronoUnit.MONTHS.between(vehicleDetails.getPurchaseDate(), LocalDate.now());
        response.setVehicleAgeMonths(months);

        response.setCurrentKm(vehicleDetails.getCurrentKm());
        response.setExtendedWarrantyPlanDto(extendedWarrantyPlanDto);

        response.setWarrantyTypeDto(warrantyTypeDto);

        if (eligibility == null || !eligibility.getIsActive()) {
            response.setEligible(false);
            response.setMessage("Selected plan and coverage are not available for this vehicle type.");
            return response;
        }

        if(vehicleDetails.getVehicleTypeDto().getId() == 2){

            response.setBasicWarrantyStatus("Not Applicable(Used)!");
            response.setSurchargeType(RuleType.USED);
        }
        else{

            BasicWarrantyStatusResponse warrantyStatus =
                    vehicleService.getBasicWarrantyStatus(vehicleDetails.getId());
            response.setBasicWarrantyStatus(warrantyStatus.getBasicWarrantyStatus());

            if("Active".equalsIgnoreCase(warrantyStatus.getBasicWarrantyStatus())){
                response.setSurchargeType(RuleType.DURING_BASIC);
            }
            else{
                response.setSurchargeType(RuleType.AFTER_BASIC);
            }
        }


        SurchargeRule surchargeRule =
                warrantyPurchaseDao.getApplicableSurcharge(
                        vehicleDetails.getVehicleTypeDto().getId(),
                        response.getSurchargeType(),
                        months.intValue(),
                        vehicleDetails.getCurrentKm());

        if (surchargeRule == null) {
            response.setEligible(false);
            return response;
        }

        response.setSurchargePercentage(surchargeRule.getSurchargePercentage());
        response.setEligible(true);
        response.setMessage("All conditions satisfied!!");

        return response;
    }

}
