package com.backend.hospital.dto;

import com.backend.hospital.model.enums.AppointmentStatus;
import com.backend.hospital.model.enums.AppointmentType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentDto {
    private Long id;
    private String appointmentNumber;
    private PatientDto patient;
    private DoctorDto doctor;
    private LocalDateTime appointmentDate;
    private LocalDateTime endTime;
    private AppointmentStatus status;
    private AppointmentType type;
    private String reason;
    private String symptoms;
    private String notes;
    private LocalDateTime createdAt;
}