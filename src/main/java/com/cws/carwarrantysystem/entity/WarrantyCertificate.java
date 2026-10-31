package com.cws.carwarrantysystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Table(name="warranty_certificates")
@NoArgsConstructor
@Getter
@Setter
@ToString
@Entity
public class WarrantyCertificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="certificate_id")
    private Long id;

    @OneToOne
    @JoinColumn(name="warranty_purchase_id",unique = true)
    private WarrantyPurchase warrantyPurchase;

    @Column(name="certificate_number",unique = true,nullable = false)
    private String certificateNumber;

    @Column(name="issue_date",nullable = false)
    private LocalDate issueDate;

    @Column(name="document_path")
    private String documentPath;

    private String status = "ISSUED";
}
