package com.cws.carwarrantysystem.service.impl;

import com.cws.carwarrantysystem.dao.VehicleDao;
import com.cws.carwarrantysystem.dao.WarrantyConfigurationDao;
import com.cws.carwarrantysystem.dto.EligibleWarrantiesDto;
import com.cws.carwarrantysystem.dto.ExtendedWarrantyPlanDto;
import com.cws.carwarrantysystem.dto.VehicleBasicWarrantyDto;
import com.cws.carwarrantysystem.dto.WarrantyTypeDto;
import com.cws.carwarrantysystem.dto.request.VehicleDetailsRequest;
import com.cws.carwarrantysystem.dto.response.BasicWarrantyStatusResponse;
import com.cws.carwarrantysystem.dto.response.VehicleDetailsResponse;
import com.cws.carwarrantysystem.entity.*;
import com.cws.carwarrantysystem.service.VehicleService;
import com.cws.carwarrantysystem.service.WarrantyConfigurationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;


@Service
public class VehicleServiceImpl implements VehicleService {

    @Autowired
    private VehicleDao vehicleDao;

    @Autowired
    private WarrantyConfigurationDao warrantyConfigurationDao;

    @Autowired
    private WarrantyConfigurationService warrantyConfigurationService;

    @Transactional
    @Override
    public VehicleDetailsResponse addVehicleDetails(VehicleDetailsRequest vehicleDetailsRequest) {

        Integer vehicleTypeId = vehicleDetailsRequest.getVehicleTypeId();
        VehicleType vehicleType = warrantyConfigurationDao.findVehicleTypeById(vehicleTypeId);

        if (vehicleType == null)
            throw new IllegalArgumentException("Enter valid vehicle type id!!");

        if (!vehicleType.getIsActive())
            throw new IllegalArgumentException("vehicle type is currently in active!");

        if (vehicleDetailsRequest.getPurchaseDate().isAfter(LocalDate.now()))
            throw new IllegalArgumentException("purchase date cannot be after today!");

        if (vehicleDetailsRequest.getCurrentKm() < 0)
            throw new IllegalArgumentException("current km cannot be less than 0");

        String registrationNumber =
                vehicleDetailsRequest.getRegistrationNumber();

        if (registrationNumber != null && !registrationNumber.isBlank()) {

            registrationNumber = registrationNumber.trim();

            if (vehicleDao.vehicleDetailsExistByRegNum(registrationNumber)) {

                throw new IllegalStateException("Vehicle with this registration number already exists !!");
            }

        }

        VehicleDetails vehicleDetails = toVehicleDetails(vehicleDetailsRequest);

        vehicleDetails.setRegistrationNumber(registrationNumber);
        vehicleDetails.setVehicleType(vehicleType);

        VehicleDetails savedVehicle = vehicleDao.saveVehicleDetails(vehicleDetails);

        if (vehicleType.getName().equalsIgnoreCase("new")) {

            VehicleBasicWarranty basicWarranty =
                    getVehicleBasicWarranty(savedVehicle);

            VehicleBasicWarranty savedWarranty = vehicleDao.saveVehicleBasicWarranty(basicWarranty);

            savedVehicle.setVehicleBasicWarranty(savedWarranty);
        }

        return toVehicleDetailsResponse(savedVehicle);
    }

    private VehicleDetails toVehicleDetails(VehicleDetailsRequest vehicleDetailsRequest) {

        VehicleDetails vehicleDetails = new VehicleDetails();

        vehicleDetails.setCustomerName(vehicleDetailsRequest.getCustomerName());
        vehicleDetails.setCustomerMobile(vehicleDetailsRequest.getCustomerMobile());
        vehicleDetails.setCurrentKm(vehicleDetailsRequest.getCurrentKm());
        vehicleDetails.setMake(vehicleDetailsRequest.getMake());
        vehicleDetails.setModel(vehicleDetailsRequest.getModel());
        vehicleDetails.setRegistrationNumber(vehicleDetailsRequest.getRegistrationNumber());
        vehicleDetails.setPurchaseDate(vehicleDetailsRequest.getPurchaseDate());
        vehicleDetails.setCreatedAt(LocalDateTime.now());

        return vehicleDetails;
    }

    private VehicleBasicWarranty getVehicleBasicWarranty(VehicleDetails vehicleDetails) {

        VehicleBasicWarranty vehicleBasicWarranty = new VehicleBasicWarranty();

        BasicWarranty basicWarranty = warrantyConfigurationDao.getBasicWarrantyById(1);

        vehicleBasicWarranty.setBasicWarranty(basicWarranty);
        vehicleBasicWarranty.setStartDate(vehicleDetails.getPurchaseDate());
        vehicleBasicWarranty.setExpiryKm(basicWarranty.getWarrantyKm());
        vehicleBasicWarranty.setExpiryDate(
                vehicleDetails.getPurchaseDate()
                        .plusMonths(basicWarranty.getWarrantyMonths())
        );

        if(vehicleDetails.getCurrentKm() >= vehicleBasicWarranty.getExpiryKm() )
        {
            vehicleBasicWarranty.setStatus("Expired");
            vehicleBasicWarranty.setActualExpiryDate(LocalDate.now());
            vehicleBasicWarranty.setExpiryReason("Km's completed!");
        }
        else if(LocalDate.now().isAfter(vehicleBasicWarranty.getExpiryDate())){
            vehicleBasicWarranty.setStatus("Expired");
            vehicleBasicWarranty.setActualExpiryDate(LocalDate.now());
            vehicleBasicWarranty.setExpiryReason("Expiry months completed!");
        }
        else
            vehicleBasicWarranty.setStatus("Active");

        vehicleBasicWarranty.setVehicleDetails(vehicleDetails);

        return vehicleBasicWarranty;
    }

    private VehicleDetailsResponse toVehicleDetailsResponse(VehicleDetails vehicleDetails) {

        VehicleDetailsResponse vehicleDetailsResponse = new VehicleDetailsResponse();

        vehicleDetailsResponse.setId(vehicleDetails.getId());
        vehicleDetailsResponse.setCustomerName(vehicleDetails.getCustomerName());
        vehicleDetailsResponse.setCustomerMobile(vehicleDetails.getCustomerMobile());
        vehicleDetailsResponse.setMake(vehicleDetails.getMake());
        vehicleDetailsResponse.setModel(vehicleDetails.getModel());
        vehicleDetailsResponse.setCreatedAt(vehicleDetails.getCreatedAt());
        vehicleDetailsResponse.setCurrentKm(vehicleDetails.getCurrentKm());
        vehicleDetailsResponse.setRegistrationNumber(vehicleDetails.getRegistrationNumber());
        vehicleDetailsResponse.setPurchaseDate(vehicleDetails.getPurchaseDate());
        vehicleDetailsResponse.setVehicleTypeDto(warrantyConfigurationService.toVehicleTypeDto(vehicleDetails.getVehicleType()));
        if (vehicleDetails.getVehicleBasicWarranty() != null) {
            vehicleDetailsResponse.setVehicleBasicWarrantyDto(
                    toVehicleBasicWarrantyDto(
                            vehicleDetails.getVehicleBasicWarranty()
                    )
            );

        } else
            vehicleDetailsResponse.setVehicleBasicWarrantyDto(null);

        return vehicleDetailsResponse;
    }

    private VehicleBasicWarrantyDto toVehicleBasicWarrantyDto(VehicleBasicWarranty vehicleBasicWarranty) {

        VehicleBasicWarrantyDto vehicleBasicWarrantyDto = new VehicleBasicWarrantyDto();

        vehicleBasicWarrantyDto.setId(vehicleBasicWarranty.getId());
        vehicleBasicWarrantyDto.setExpiryDate(vehicleBasicWarranty.getExpiryDate());
        vehicleBasicWarrantyDto.setStatus(vehicleBasicWarranty.getStatus());
        vehicleBasicWarrantyDto.setExpiryKm(vehicleBasicWarranty.getExpiryKm());
        vehicleBasicWarrantyDto.setExpiryReason(vehicleBasicWarranty.getExpiryReason());
        vehicleBasicWarrantyDto.setActualExpiryDate(vehicleBasicWarranty.getActualExpiryDate());
        vehicleBasicWarrantyDto.setStartDate(vehicleBasicWarranty.getStartDate());

        return vehicleBasicWarrantyDto;
    }

    @Override
    @Transactional
    public VehicleDetailsResponse getVehicleDetailsById(Long id) {

        VehicleDetails vehicleDetails = vehicleDao.getVehicleDetailsById(id);

        if (vehicleDetails == null)
            return null;

        return toVehicleDetailsResponse(vehicleDetails);
    }

    @Override
    @Transactional
    public VehicleDetailsResponse updateOdometerReading(Long id, Integer reading) {

        VehicleDetails vehicleDetails = vehicleDao.getVehicleDetailsById(id);

        if (vehicleDetails == null)
            throw new RuntimeException("Vehicle details with this id not found!!");

        if (reading < vehicleDetails.getCurrentKm())
            throw new IllegalArgumentException("new reading cannot be less than or equal to old reading!!");

        vehicleDetails.setCurrentKm(reading);

        if (vehicleDetails.getVehicleType().getId() == 1 &&
                vehicleDetails.getVehicleBasicWarranty().getStatus().equalsIgnoreCase("active")) {

            VehicleBasicWarranty vehicleBasicWarranty = vehicleDetails.getVehicleBasicWarranty();

            if (!vehicleBasicWarranty.getExpiryDate().isAfter(LocalDate.now())) {

                vehicleBasicWarranty.setStatus("Expired");
                vehicleBasicWarranty.setActualExpiryDate(vehicleBasicWarranty.getExpiryDate());
                vehicleBasicWarranty.setExpiryReason("Basic warranty months completed!!");
            } else if (vehicleBasicWarranty.getExpiryKm() <= vehicleDetails.getCurrentKm()) {

                vehicleBasicWarranty.setStatus("Expired");
                vehicleBasicWarranty.setActualExpiryDate(LocalDate.now());
                vehicleBasicWarranty.setExpiryReason("Basic warranty Kilometers completed!!");
            }
        }

        return toVehicleDetailsResponse(vehicleDetails);
    }

    @Override
    @Transactional
    public VehicleBasicWarrantyDto getVehicleBasicWarranty(Long id) {

        VehicleDetails vehicleDetails = vehicleDao.getVehicleDetailsById(id);

        if (vehicleDetails == null)
            throw new IllegalArgumentException("no vehicle with this id!! cant get basic warranty details!");

        VehicleBasicWarranty vehicleBasicWarranty = vehicleDetails.getVehicleBasicWarranty();

        if (vehicleBasicWarranty == null)
            return null;

        return toVehicleBasicWarrantyDto(vehicleBasicWarranty);
    }

    @Override
    @Transactional
    public BasicWarrantyStatusResponse getBasicWarrantyStatus(Long id) {

        VehicleDetails vehicleDetails = vehicleDao.getVehicleDetailsById(id);

        if (vehicleDetails == null)
            throw new IllegalArgumentException("no vehicle with this id!! cant get basic warranty details!");

        VehicleBasicWarranty vehicleBasicWarranty = vehicleDetails.getVehicleBasicWarranty();

        if (vehicleBasicWarranty == null)
            return null;

        return toBasicWarrantyStatusResponse(vehicleBasicWarranty , vehicleDetails);
    }

    private BasicWarrantyStatusResponse toBasicWarrantyStatusResponse(VehicleBasicWarranty vehicleBasicWarranty ,
                                                                      VehicleDetails vehicleDetails){

        BasicWarrantyStatusResponse response = new BasicWarrantyStatusResponse();

        LocalDate today = LocalDate.now();

        if ("Active".equalsIgnoreCase(vehicleBasicWarranty.getStatus())
                && !today.isBefore(vehicleBasicWarranty.getExpiryDate())) {

            response.setBasicWarrantyStatus("Expired");
            response.setExpiryRule("Expired as warranty period completed!");

        } else {

            response.setBasicWarrantyStatus(vehicleBasicWarranty.getStatus());
            response.setExpiryRule(vehicleBasicWarranty.getExpiryReason());
        }

        response.setVehicleId(vehicleDetails.getId());

        Long monthsBetween = ChronoUnit.MONTHS.between(vehicleBasicWarranty.getStartDate(), LocalDate.now());
        response.setVehicleAgeMonths(monthsBetween);

        response.setCurrentKm(vehicleDetails.getCurrentKm());
        response.setRemainingKm(Math.max(0, vehicleBasicWarranty.getExpiryKm() - vehicleDetails.getCurrentKm()));

        long remainingMonths = ChronoUnit.MONTHS.between(LocalDate.now(), vehicleBasicWarranty.getExpiryDate());
        response.setRemainingMonths(Math.max(0, remainingMonths));

        return response;
    }

    @Override
    @Transactional
    public EligibleWarrantiesDto getEligibleWarrantiesById(Long vehicleId) {

        VehicleDetails vehicleDetails = vehicleDao.getVehicleDetailsById(vehicleId);

        if (vehicleDetails == null)
            throw new IllegalArgumentException("no vehicle with this id!! cant get basic warranty details!");

        EligibleWarrantiesDto eligibleWarrantiesDto = new EligibleWarrantiesDto();

        List<WarrantyTypeDto> warrantyTypeDtos =  warrantyConfigurationService.getAllWarrantyTypes();

        List<ExtendedWarrantyPlanDto> warrantyPlanDtos = warrantyConfigurationService.getAllExtendedWarrantyPlans();

        List<WarrantyPurchase> warrantyPurchases = vehicleDetails.getWarrantyPurchases();

        if(warrantyPurchases.isEmpty())
            eligibleWarrantiesDto.setWarrantyPlanDtos(warrantyPlanDtos);
        else
        {
            int size = warrantyPurchases.size();
            Long planId = warrantyPurchases.get(size-1).getId();

            List<ExtendedWarrantyPlanDto> extendedWarrantyPlans = new ArrayList<>();

            for(ExtendedWarrantyPlanDto extendedWarrantyPlanDto: warrantyPlanDtos)
            {
                if(extendedWarrantyPlanDto.getId()>planId)
                    extendedWarrantyPlans.add(extendedWarrantyPlanDto);
            }

            if(extendedWarrantyPlans.isEmpty())
                throw new RuntimeException("There are no eligible plans because you have used the max plan.");

            eligibleWarrantiesDto.setWarrantyPlanDtos(extendedWarrantyPlans);
        }
        if (vehicleDetails.getVehicleType().getId() == 1)
            eligibleWarrantiesDto.setWarrantyTypeDtos(warrantyTypeDtos);
        else
        {
            for (WarrantyTypeDto warrantyTypeDto : warrantyTypeDtos) {
                if (warrantyTypeDto.getId() == 1)
                    eligibleWarrantiesDto.getWarrantyTypeDtos().add(warrantyTypeDto);
            }
        }

        return eligibleWarrantiesDto;
    }
}
