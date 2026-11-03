package com.cws.carwarrantysystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Table(name="warranty_purchases")
@NoArgsConstructor
@Getter
@Setter
@ToString
@Entity
public class WarrantyPurchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="warranty_purchase_id")
    private Long id;

    @ManyToOne
    @JoinColumn(name="vehicle_id")
    private VehicleDetails vehicleDetails;

    @ManyToOne
    @JoinColumn(name="plan_id")
    private ExtendedWarrantyPlan extendedWarrantyPlan;

    @ManyToOne
    @JoinColumn(name="warranty_type_id")
    private WarrantyType warrantyType;

    @Column(name="purchase_date",nullable = false)
    private LocalDate purchaseDate;

    @Column(name="purchase_km",nullable = false)
    private Integer purchaseKm;

    @Column(name="warranty_start_date",nullable = false)
    private LocalDate warrantyStartDate;

    @Column(name="warranty_end_date",nullable = false)
    private LocalDate warrantyEndDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "status")
    private String status = "ACTIVE";

    @OneToOne(mappedBy = "warrantyPurchase",cascade = CascadeType.ALL)
    private WarrantyPurchasePricing warrantyPurchasePricing;

    @OneToOne(mappedBy = "warrantyPurchase" , cascade = CascadeType.ALL)
    private WarrantyCertificate warrantyCertificate;
}
