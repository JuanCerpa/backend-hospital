package com.backend.hospital.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicalExamDto {
    private Long id;
    private String examType;
    private String results;
    private String notes;
    private LocalDateTime performedDate;
    private String fileUrl;
    private LocalDateTime createdAt;
}