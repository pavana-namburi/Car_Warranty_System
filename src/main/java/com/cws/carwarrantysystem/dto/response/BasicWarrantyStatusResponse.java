package com.cws.carwarrantysystem.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@NoArgsConstructor
@Getter
@Setter
@ToString
public class BasicWarrantyStatusResponse {

    private Long vehicleId;
    private String basicWarrantyStatus;
    private Long vehicleAgeMonths;
    private Integer currentKm;
    private Long remainingMonths;
    private Integer remainingKm;
    private String expiryRule;

}
