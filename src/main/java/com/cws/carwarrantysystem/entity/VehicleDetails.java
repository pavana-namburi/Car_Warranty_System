package com.cws.carwarrantysystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table(name="vehicle_details")
@NoArgsConstructor
@Getter
@Setter
@ToString
@Entity
public class VehicleDetails {

    @Column(name="vehicle_id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="customer_name",nullable = false)
    private String customerName;

    @Column(name="customer_mobile")
    private String customerMobile;

    @Column(name="registration_number",unique = true)
    private String registrationNumber;

    @ManyToOne
    @JoinColumn(name="vehicle_type_id")
    private VehicleType vehicleType;

    private String make;

    private String model;

    @Column(name="purchase_date",nullable = false)
    private LocalDate purchaseDate;

    @Column(name = "current_km",nullable = false)
    private Integer currentKm = 0;

    @Column(name="created_at")
    private LocalDateTime createdAt;

    @OneToOne(mappedBy = "vehicleDetails",cascade = CascadeType.ALL)
    private VehicleBasicWarranty vehicleBasicWarranty;

    @OneToMany(mappedBy = "vehicleDetails",cascade = CascadeType.ALL)
    private List<WarrantyPurchase> warrantyPurchases = new ArrayList<>();
}
