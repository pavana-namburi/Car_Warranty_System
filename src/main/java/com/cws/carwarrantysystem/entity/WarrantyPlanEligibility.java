package com.cws.carwarrantysystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name="warranty_plan_eligibility")
@NoArgsConstructor
@Getter
@Setter
@ToString
public class WarrantyPlanEligibility {

    @Column(name="eligibility_id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name="vehicle_type_id",unique = true)
    private VehicleType vehicleType;

    @ManyToOne
    @JoinColumn(name="plan_id",unique = true)
    private ExtendedWarrantyPlan extendedWarrantyPlan;

    @ManyToOne
    @JoinColumn(name="warranty_type_id",unique = true)
    private WarrantyType warrantyType;

    @Column(name="is_active")
    private Boolean isActive = true;
}
