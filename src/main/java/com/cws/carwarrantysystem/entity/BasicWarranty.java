package com.cws.carwarrantysystem.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Entity
@Table(name="basic_warranty")
@NoArgsConstructor
@Getter
@Setter
@ToString
public class BasicWarranty {

    @Column(name="basic_warranty_id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name="vehicle_type_id")
    private VehicleType vehicleType;

    @Column(name="warranty_months",nullable = false)
    private Integer warrantyMonths;

    @Column(name="warranty_km",nullable = false)
    private Integer warrantyKm;

    @Column(name="expiry_condition")
    private String expiryCondition = "WHICHEVER_FIRST";

    @Column(name="effective_from")
    private LocalDate effectiveFrom;

    @Column(name="effective_to")
    private LocalDate effectiveTo;

    @Column(name="is_active")
    private Boolean isActive = true;

}
