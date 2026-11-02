package com.cws.carwarrantysystem.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class WarrantyPurchaseRequest {

    private Long vehicleId;
    private Integer planId;
    private Integer warrantyTypeId;
    private Integer purchaseKm;
    private Boolean customerConsent;

}
