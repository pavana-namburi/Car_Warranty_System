package com.cws.carwarrantysystem.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class WarrantyPurchaseResponse {

    private Long purchaseId;
    private Long vehicleId;
    private String vehicleTypeName;
    private Integer extendedWarrantyPlanId;
    private Integer warrantyTypeId;
    private LocalDate purchaseDate;
    private LocalDate warrantyStartDate;
    private LocalDate warrantyEndDate;
    private LocalDateTime createdAt;
    private String status;
    private WarrantyPurchasePricingResponse warrantyPurchasePricing;
    private WarrantyCertificateResponse certificateResponse;
}
