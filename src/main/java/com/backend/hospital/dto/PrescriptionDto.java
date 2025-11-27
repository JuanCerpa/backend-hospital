package com.backend.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionDto {
    private Long id;
    private MedicineDto medicine;
    private String dosage;
    private String frequency;
    private String duration;
    private String instructions;
    private Integer quantityPrescribed;
    private Boolean isDispensed;
    private LocalDateTime createdAt;
}