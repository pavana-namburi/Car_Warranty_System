package com.cws.carwarrantysystem.dto.response;

import com.cws.carwarrantysystem.dto.VehicleBasicWarrantyDto;
import com.cws.carwarrantysystem.dto.VehicleTypeDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;

@NoArgsConstructor
@Getter
@Setter
@ToString
public class VehicleDetailsResponse {

    private Long id;
    private String customerName;
    private String customerMobile;
    private String registrationNumber;
    private VehicleTypeDto vehicleTypeDto;
    private String make;
    private String model;
    private LocalDate purchaseDate;
    private Integer currentKm;
    private LocalDateTime createdAt;
    private VehicleBasicWarrantyDto vehicleBasicWarrantyDto;

}
