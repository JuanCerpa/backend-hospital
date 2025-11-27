package com.backend.hospital.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateMedicalRecordRequest {
    @NotNull
    private Long appointmentId;

    private String symptoms;
    private String diagnosis;
    private String treatment;
    private String notes;
    private VitalSignsDto vitalSigns;
    private List<CreatePrescriptionRequest> prescriptions;
}