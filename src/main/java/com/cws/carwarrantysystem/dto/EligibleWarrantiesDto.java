package com.cws.carwarrantysystem.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class EligibleWarrantiesDto {

    private List<WarrantyTypeDto> warrantyTypeDtos = new ArrayList<>();
    private List<ExtendedWarrantyPlanDto> warrantyPlanDtos = new ArrayList<>();
}
