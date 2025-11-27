package com.backend.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateDoctorRequest {
    @NotBlank
    private String specialty;

    @NotBlank
    private String licenseNumber;

    private BigDecimal consultationFee;
    private Integer yearsExperience;
    private String education;
    private String workSchedule;
}