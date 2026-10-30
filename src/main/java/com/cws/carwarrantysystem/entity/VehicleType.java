package com.cws.carwarrantysystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name="vehicle_types")
@NoArgsConstructor
@Getter
@Setter
@ToString
public class VehicleType {

    @Column(name="vehicle_type_id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name="vehicle_type_name",unique = true,nullable = false)
    private String name;

    @Column(name="is_active")
    private Boolean isActive = true;
}
