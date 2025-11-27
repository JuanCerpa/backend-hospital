package com.backend.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsDto {
    private Long totalPatients;
    private Long totalDoctors;
    private Long totalAppointments;
    private Long totalAppointmentsToday;
    private Double monthlyRevenue;
    private Long pendingInvoices;

    private Object appointmentsBySpecialty;
    private Object appointmentsByStatus;
}