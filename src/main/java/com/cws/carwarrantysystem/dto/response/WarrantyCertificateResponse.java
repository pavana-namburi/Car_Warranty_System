package com.cws.carwarrantysystem.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class WarrantyCertificateResponse {

    private Long id;
    private String certificateNumber;
    private LocalDate issueDate;
    private String status;
    private String documentPath;

}
