package com.backend.hospital.dto;

import com.backend.hospital.model.enums.AppointmentType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateAppointmentRequest {
    @NotNull
    private Long doctorId;

    @NotNull
    private LocalDateTime appointmentDate;

    @NotNull
    private AppointmentType type;

    private String reason;
    private String symptoms;
}