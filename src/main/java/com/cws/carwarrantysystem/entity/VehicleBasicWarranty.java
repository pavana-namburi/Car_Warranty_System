package com.cws.carwarrantysystem.entity;

import jakarta.persistence.*;
import java.time.LocalDate;



public class VehicleBasicWarranty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="vehicle_basic_warranty_id")
    private Long id;

    @OneToOne
    @JoinColumn(name="vehicle_id")
    private VehicleDetails vehicleDetails;

    @OneToOne
    @JoinColumn(name="basic_warranty_id")
    private BasicWarranty basicWarranty;

    @Column(name="start_date",nullable = false)
    private LocalDate startDate;

    @Column(name="expiry_date")
    private LocalDate expiryDate;

    @Column(name="expiry_km",nullable = false)
    private Integer expiryKm;

    @Column(name="actual_expiry_date")
    private LocalDate actualExpiryDate;

    @Column(name="expiry_reason")
    private String expiryReason;

    private String status= "Active";
}
