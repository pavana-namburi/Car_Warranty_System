package com.cws.carwarrantysystem.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@NoArgsConstructor
@Getter
@Setter
@ToString
public class VehicleBasicWarrantyDto {

    private Long id;
    private LocalDate startDate;
    private LocalDate expiryDate;
    private Integer expiryKm;
    private LocalDate actualExpiryDate;
    private String expiryReason;
    private String status;
}
