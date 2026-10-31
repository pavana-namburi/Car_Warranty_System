package com.cws.carwarrantysystem.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Entity
@Table(name="extended_warranty_plans")
@NoArgsConstructor
@Getter
@Setter
@ToString
public class ExtendedWarrantyPlan {

    @Column(name="plan_id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name="plan_name",nullable = false)
    private String name;

    @Column(name="warranty_months",nullable = false)
    private Integer warrantyMonths;

    @Column(name="warranty_km",nullable = false)
    private Integer warrantyKm;

    @Column(name="base_price",nullable = false)
    private Double basePrice;

    @Column(name="effective_from")
    private LocalDate effectiveFrom;

    @Column(name="effective_to")
    private LocalDate effectiveTo;

    @Column(name="is_active")
    private Boolean isActive = true;

}
