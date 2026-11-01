package com.cws.carwarrantysystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;


@Table(name="vehicle_basic_warranties")
@NoArgsConstructor
@Getter
@Setter
@ToString
@Entity
public class VehicleBasicWarranty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="vehicle_basic_warranty_id")
    private Long id;

    @OneToOne
    @JoinColumn(name="vehicle_id")
    private VehicleDetails vehicleDetails;

    @ManyToOne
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
    private String expiryReason = "Which_Ever_First";

    private String status= "Active";
}
