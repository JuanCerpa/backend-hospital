package com.backend.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorDto {
    private Long id;
    private UserDto user;
    private String specialty;
    private String licenseNumber;
    private BigDecimal consultationFee;
    private Integer yearsExperience;
    private String education;
    private String workSchedule;
    private Double rating;
    private Integer totalReviews;
}