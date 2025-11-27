package com.backend.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateMedicalExamRequest {
    @NotBlank
    private String examType;

    private String results;
    private String notes;
    private LocalDateTime performedDate;
    private String fileUrl;
}