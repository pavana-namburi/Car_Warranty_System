package com.cws.carwarrantysystem.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@NoArgsConstructor
@Getter
@Setter
@ToString
public class VehicleDetailsRequest {

    private String customerName;
    private String customerMobile;
    private String registrationNumber;
    private Integer vehicleTypeId;
    private String make;
    private String model;
    private LocalDate purchaseDate;
    private Integer currentKm;

}
