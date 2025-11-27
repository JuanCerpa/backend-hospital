package com.backend.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMedicalRecordRequest {
    private String symptoms;
    private String diagnosis;
    private String treatment;
    private String notes;
    private VitalSignsDto vitalSigns;
}