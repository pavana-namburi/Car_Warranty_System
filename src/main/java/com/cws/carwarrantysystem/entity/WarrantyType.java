package com.cws.carwarrantysystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Entity
@Table(name="warranty_types")
@NoArgsConstructor
@Getter
@Setter
@ToString
public class WarrantyType {

    @Column(name="warranty_type_id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name="warranty_type_name",unique = true,nullable = false)
    private String name;

    @Column(name="price_multiplier",nullable = false)
    private Double priceMultiplier;

    @Column(name="coverage_description")
    private String coverageDescription;

    @Column(name="is_active")
    private Boolean isActive = true;

}
