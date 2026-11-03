package com.cws.carwarrantysystem.service.impl;

import com.cws.carwarrantysystem.dao.VehicleDao;
import com.cws.carwarrantysystem.dao.WarrantyConfigurationDao;
import com.cws.carwarrantysystem.dao.WarrantyPurchaseDao;
import com.cws.carwarrantysystem.dto.ExtendedWarrantyPlanDto;
import com.cws.carwarrantysystem.dto.VehicleTypeDto;
import com.cws.carwarrantysystem.dto.WarrantyTypeDto;
import com.cws.carwarrantysystem.dto.request.WarrantyEligibilityRequest;
import com.cws.carwarrantysystem.dto.request.WarrantyPricingRequest;
import com.cws.carwarrantysystem.dto.request.WarrantyPurchaseRequest;
import com.cws.carwarrantysystem.dto.response.*;
import com.cws.carwarrantysystem.entity.*;
import com.cws.carwarrantysystem.enums.RuleType;
import com.cws.carwarrantysystem.service.VehicleService;
import com.cws.carwarrantysystem.service.WarrantyConfigurationService;
import com.cws.carwarrantysystem.service.WarrantyPurchaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class WarrantyPurchaseServiceImpl implements WarrantyPurchaseService {

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private WarrantyPurchaseDao warrantyPurchaseDao;

    @Autowired
    private WarrantyConfigurationService warrantyConfigurationService;

    @Autowired
    private VehicleDao vehicleDao;

    @Autowired
    private WarrantyConfigurationDao configurationDao;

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

        response.setSurchargeId(surchargeRule.getId());
        response.setSurchargePercentage(surchargeRule.getSurchargePercentage());
        response.setEligible(true);
        response.setMessage("All conditions satisfied!!");

        return response;
    }

    @Override
    @Transactional
    public WarrantyPricingResponse getWarrantyPricing(WarrantyPricingRequest request){

        WarrantyEligibilityRequest eligibilityRequest = new WarrantyEligibilityRequest();

        eligibilityRequest.setWarrantyTypeId(request.getWarrantyTypeId());
        eligibilityRequest.setExtendedWarrantyPlanId(request.getPlanId());
        eligibilityRequest.setVehicleId(request.getVehicleId());
        eligibilityRequest.setCurrentKm(request.getCurrentKm());

        WarrantyEligibilityResponse eligibilityResponse = checkWarrantyEligibility(eligibilityRequest);

        if(!eligibilityResponse.getEligible())
            throw new RuntimeException("Vehicle not eligible for Warranty Plan!!");

        Double basePrice = eligibilityResponse.getExtendedWarrantyPlanDto().getBasePrice();
        Double multiplier = eligibilityResponse.getWarrantyTypeDto().getPriceMultiplier();
        Double surchargePercentage = eligibilityResponse.getSurchargePercentage();

        double coveragePrice = basePrice * multiplier;

        double surchargeAmount =
                coveragePrice * (surchargePercentage / 100);

        Double finalPrice = coveragePrice + surchargeAmount;

        WarrantyPricingResponse response = new WarrantyPricingResponse();

        response.setFinalPrice(finalPrice);
        response.setCoverageType(eligibilityResponse.getWarrantyTypeDto().getName());
        response.setVehicleId(request.getVehicleId());
        response.setDurationMonths(eligibilityResponse.getExtendedWarrantyPlanDto().getWarrantyMonths());
        response.setSurchargePercentage(eligibilityResponse.getSurchargePercentage());
        response.setPlanName(eligibilityResponse.getExtendedWarrantyPlanDto().getName());
        response.setSurchargeAmount(surchargeAmount);
        response.setSurchargeType(eligibilityResponse.getSurchargeType());
        response.setPlanId(eligibilityResponse.getExtendedWarrantyPlanDto().getId());
        response.setVehicleType(eligibilityResponse.getVehicleTypeDto().getName());
        response.setCoveragePrice(coveragePrice);

        response.setTaxAmount(0.0);
        response.setTotalAmount(response.getFinalPrice() + response.getTaxAmount());

        return response;
    }

    @Override
    @Transactional
    public WarrantyPurchaseResponse purchaseWarranty(WarrantyPurchaseRequest request){

        if(!request.getCustomerConsent())
            throw new RuntimeException("Cannot create purchase! customer consent is false!");

        WarrantyEligibilityRequest eligibilityRequest = new WarrantyEligibilityRequest();

        eligibilityRequest.setVehicleId(request.getVehicleId());
        eligibilityRequest.setWarrantyTypeId(request.getWarrantyTypeId());
        eligibilityRequest.setExtendedWarrantyPlanId(request.getPlanId());
        eligibilityRequest.setCurrentKm(request.getCurrentKm());

        WarrantyEligibilityResponse eligibilityResponse = checkWarrantyEligibility(eligibilityRequest);

        if(!eligibilityResponse.getEligible())
            throw new RuntimeException("Vehicle is not eligible for Warranty! cannot make the purchase!");

        WarrantyPricingRequest pricingRequest = new WarrantyPricingRequest();

        pricingRequest.setWarrantyTypeId(request.getWarrantyTypeId());
        pricingRequest.setPlanId(request.getPlanId());
        pricingRequest.setVehicleId(request.getVehicleId());
        pricingRequest.setCurrentKm(request.getCurrentKm());

        WarrantyPricingResponse pricingResponse = getWarrantyPricing(pricingRequest);

        WarrantyPurchase warrantyPurchase = new WarrantyPurchase();

        VehicleDetails vehicleDetails = vehicleDao.getVehicleDetailsById(request.getVehicleId());

        warrantyPurchase.setVehicleDetails(vehicleDetails);
        warrantyPurchase.setWarrantyType(
                configurationDao.getWarrantyTypeById(request.getWarrantyTypeId()));
        warrantyPurchase.setExtendedWarrantyPlan(
                configurationDao.getExtendedWarrantyPlanById(request.getPlanId()));
        warrantyPurchase.setPurchaseDate(LocalDate.now());
        warrantyPurchase.setPurchaseKm(request.getCurrentKm());
        warrantyPurchase.setCreatedAt(LocalDateTime.now());

        if(vehicleDetails.getVehicleType().getId() == 1 &&
                "Active".equalsIgnoreCase(vehicleDetails.getVehicleBasicWarranty().getStatus()) ) {

                warrantyPurchase.setWarrantyStartDate(
                        vehicleDetails.getVehicleBasicWarranty().getExpiryDate().plusDays(1));
        }
        else if( (vehicleDetails.getVehicleType().getId() == 1 &&
                "Expired".equalsIgnoreCase(vehicleDetails.getVehicleBasicWarranty().getStatus())) ||
                vehicleDetails.getVehicleType().getId() == 2){

            WarrantyPurchase oldPurchase =
                    vehicleDetails.getWarrantyPurchases().isEmpty()? null : vehicleDetails.getWarrantyPurchases().getLast();

            if(oldPurchase == null || !"Active".equalsIgnoreCase(oldPurchase.getStatus()))
                warrantyPurchase.setWarrantyStartDate(LocalDate.now());
            else
                warrantyPurchase.setWarrantyStartDate(oldPurchase.getWarrantyEndDate().plusDays(1));
        }


        warrantyPurchase.setWarrantyEndDate(
                warrantyPurchase.getWarrantyStartDate().plusMonths(
                        eligibilityResponse.getExtendedWarrantyPlanDto().getWarrantyMonths()));

        WarrantyCertificate warrantyCertificate = new WarrantyCertificate();

        warrantyCertificate.setWarrantyPurchase(warrantyPurchase);
        warrantyCertificate.setCertificateNumber(UUID.randomUUID().toString().replace("-", "").substring(0, 5));
        warrantyCertificate.setIssueDate(LocalDate.now());

        warrantyPurchase.setWarrantyCertificate(warrantyCertificate);

        WarrantyPurchase savedPurchase = warrantyPurchaseDao.saveWarrantyPurchase(warrantyPurchase);

        vehicleDetails.getWarrantyPurchases().add(savedPurchase);

        WarrantyPurchasePricing warrantyPurchasePricing =
                createWarrantyPurchasePricing(eligibilityResponse , pricingResponse);

        warrantyPurchasePricing.setWarrantyPurchase(savedPurchase);

        WarrantyPurchasePricing savedPricing = warrantyPurchaseDao.saveWarrantyPurchasePricing(warrantyPurchasePricing);

        return toWarrantyPurchaseResponse(savedPurchase , savedPricing);
    }

    private WarrantyPurchasePricing createWarrantyPurchasePricing
            (WarrantyEligibilityResponse eligibilityResponse, WarrantyPricingResponse pricingResponse){

        WarrantyPurchasePricing pricing = new WarrantyPurchasePricing();

        pricing.setBasePrice(eligibilityResponse.getExtendedWarrantyPlanDto().getBasePrice());
        pricing.setCoveragePrice(pricingResponse.getCoveragePrice());
        pricing.setCoverageMultiplier(eligibilityResponse.getWarrantyTypeDto().getPriceMultiplier());
        pricing.setSurchargePercentage(pricingResponse.getSurchargePercentage());
        pricing.setSurchargeAmount(pricingResponse.getSurchargeAmount());
        pricing.setFinalPrice(pricingResponse.getFinalPrice());
        pricing.setTaxAmount(pricingResponse.getTaxAmount());
        pricing.setTotalAmount(pricingResponse.getTotalAmount());
        pricing.setSurchargeRule(warrantyPurchaseDao.getSurchargeRuleById(eligibilityResponse.getSurchargeId()));

        return pricing;
    }


    private WarrantyPurchaseResponse toWarrantyPurchaseResponse(WarrantyPurchase purchase,
                                                                WarrantyPurchasePricing pricing){

        WarrantyPurchaseResponse response = new WarrantyPurchaseResponse();

        response.setPurchaseId(purchase.getId());
        response.setPurchaseDate(purchase.getPurchaseDate());
        response.setWarrantyTypeId(purchase.getWarrantyType().getId());
        response.setStatus(purchase.getStatus());
        response.setCreatedAt(purchase.getCreatedAt());
        response.setWarrantyStartDate(purchase.getWarrantyStartDate());
        response.setWarrantyEndDate(purchase.getWarrantyEndDate());
        response.setVehicleId(purchase.getVehicleDetails().getId());
        response.setExtendedWarrantyPlanId(purchase.getExtendedWarrantyPlan().getId());
        response.setVehicleTypeName(purchase.getVehicleDetails().getVehicleType().getName());

        WarrantyPurchasePricingResponse pricingResponse = toWarrantyPurchasePricingResponse(pricing);
        response.setWarrantyPurchasePricing(pricingResponse);

        WarrantyCertificateResponse certificateResponse = getCertificateResponse(purchase);

        response.setCertificateResponse(certificateResponse);

        return response;
    }

    private WarrantyCertificateResponse getCertificateResponse(WarrantyPurchase purchase) {

        WarrantyCertificateResponse certificateResponse = new WarrantyCertificateResponse();
        certificateResponse.setId(purchase.getWarrantyCertificate().getId());
        certificateResponse.setCertificateNumber(purchase.getWarrantyCertificate().getCertificateNumber());
        certificateResponse.setIssueDate(purchase.getWarrantyCertificate().getIssueDate());
        certificateResponse.setDocumentPath(purchase.getWarrantyCertificate().getDocumentPath());
        certificateResponse.setStatus(purchase.getWarrantyCertificate().getStatus());

        return certificateResponse;
    }

    private WarrantyPurchasePricingResponse toWarrantyPurchasePricingResponse(
            WarrantyPurchasePricing pricing) {

        WarrantyPurchasePricingResponse response =
                new WarrantyPurchasePricingResponse();

        response.setId(pricing.getId());
        response.setBasePrice(pricing.getBasePrice());
        response.setCoverageMultiplier(pricing.getCoverageMultiplier());
        response.setCoveragePrice(pricing.getCoveragePrice());
        response.setSurchargeRuleId(pricing.getSurchargeRule().getId());
        response.setSurchargePercentage(pricing.getSurchargePercentage());
        response.setSurchargeAmount(pricing.getSurchargeAmount());
        response.setFinalPrice(pricing.getFinalPrice());
        response.setTaxAmount(pricing.getTaxAmount());
        response.setTotalAmount(pricing.getTotalAmount());

        return response;
    }

}
