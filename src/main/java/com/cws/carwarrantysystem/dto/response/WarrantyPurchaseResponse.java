package com.cws.carwarrantysystem.dto.response;

import com.cws.carwarrantysystem.dto.ExtendedWarrantyPlanDto;
import com.cws.carwarrantysystem.dto.VehicleTypeDto;
import com.cws.carwarrantysystem.dto.WarrantyTypeDto;
import com.cws.carwarrantysystem.entity.WarrantyCertificate;
import com.cws.carwarrantysystem.entity.WarrantyPurchasePricing;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class WarrantyPurchaseResponse {

    private Integer purchaseId;
    private Long vehicleId;
    private VehicleTypeDto vehicleTypeDto;
    private ExtendedWarrantyPlanDto extendedWarrantyPlanDto;
    private WarrantyTypeDto warrantyTypeDto;
    private LocalDate purchaseDate;
    private Integer purchaseKm;
    private LocalDate warrantyStartDate;
    private LocalDate warrantyEndDate;
    private LocalDateTime createdAt;
    private String status;
    private WarrantyPurchasePricing warrantyPurchasePricing;
    private WarrantyCertificate warrantyCertificate;

}
