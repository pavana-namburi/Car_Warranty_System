package com.cws.carwarrantysystem.entity;

import com.cws.carwarrantysystem.enums.RuleType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Table(name="surcharge_rules")
@NoArgsConstructor
@Getter
@Setter
@ToString
@Entity
public class SurchargeRule {

    @Column(name="surcharge_rule_id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name="vehicle_type_id")
    private VehicleType vehicleType;

    @Column(name="rule_name",nullable = false)
    private String ruleName;

    @Column(name="rule_type",nullable = false)
    @Enumerated(value = EnumType.STRING)
    private RuleType ruleType;

    @Column(name="min_vehicle_months")
    private Integer minVehicleMonths;

    @Column(name="max_vehicle_months")
    private Integer maxVehicleMonths;

    @Column(name="min_km")
    private Integer minKm;

    @Column(name="max_km")
    private Integer maxKm;

    @Column(name="surcharge_percentage",nullable = false)
    private double surchargePercentage;

    @Column(name="effective_from")
    private LocalDate effectiveFrom;

    @Column(name="effective_to")
    private LocalDate effectiveTo;

    @Column(name="is_active")
    private Boolean isActive = true;
    
}
