package com.cws.carwarrantysystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Table(name="warranty_purchase_pricing")
@NoArgsConstructor
@Getter
@Setter
@ToString
@Entity
public class WarrantyPurchasePricing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="pricing_id")
    private Long id;

    @OneToOne
    @JoinColumn(name="warranty_purchase_id",unique = true)
    private WarrantyPurchase warrantyPurchase;

    @Column(name="base_price",nullable = false)
    private double basePrice;

    @Column(name="coverage_multiplier",nullable = false)
    private double coverageMultiplier;

    @Column(name="coverage_price",nullable = false)
    private double coveragePrice;

    @ManyToOne
    @JoinColumn(name="surcharge_rule_id")
    private SurchargeRule surchargeRule;

    @Column(name="surcharge_percentage")
    private double surchargePercentage = 0;

    @Column(name="surcharge_amount")
    private double surchargeAmount=0;

    @Column(name="final_price",nullable = false)
    private double finalPrice;

    @Column(name="tax_amount")
    private double taxAmount = 0;

    @Column(name="total_amount",nullable = false)
    private double totalAmount;

}
