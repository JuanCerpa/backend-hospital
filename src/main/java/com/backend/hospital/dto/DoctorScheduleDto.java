package com.backend.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorScheduleDto {
    private String dayOfWeek;
    private String startTime;
    private String endTime;
    private boolean available;
}