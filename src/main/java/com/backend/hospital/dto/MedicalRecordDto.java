package com.backend.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicalRecordDto {
    private Long id;
    private PatientDto patient;
    private DoctorDto doctor;
    private AppointmentDto appointment;
    private LocalDateTime visitDate;
    private String symptoms;
    private String diagnosis;
    private String treatment;
    private String notes;
    private VitalSignsDto vitalSigns;
    private List<PrescriptionDto> prescriptions;
    private List<MedicalExamDto> medicalExams;
    private LocalDateTime createdAt;
}