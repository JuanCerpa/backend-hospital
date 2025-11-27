package com.backend.hospital.controller;

import com.backend.hospital.dto.*;
import com.backend.hospital.model.enums.AppointmentStatus;
import com.backend.hospital.service.AppointmentService;
import com.backend.hospital.service.JwtService;
import com.backend.hospital.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private JwtService jwtService;

    @PostMapping
    public ResponseEntity<ApiResponse<AppointmentDto>> createAppointment(
            @Valid @RequestBody CreateAppointmentRequest request,
            @RequestHeader("Authorization") String token) {

        String userEmail = extractEmailFromToken(token);
        AppointmentDto appointmentDto = appointmentService.createAppointment(request, userEmail);
        return ResponseEntity.ok(ApiResponse.success(appointmentDto, "Cita creada exitosamente"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AppointmentDto>> getAppointmentById(@PathVariable Long id) {
        AppointmentDto appointmentDto = appointmentService.getAppointmentById(id);
        return ResponseEntity.ok(ApiResponse.success(appointmentDto, "Cita obtenida exitosamente"));
    }

    @GetMapping("/my-appointments")
    public ResponseEntity<ApiResponse<List<AppointmentDto>>> getPatientAppointments(@RequestHeader("Authorization") String token) {
        String userEmail = extractEmailFromToken(token);
        List<AppointmentDto> appointments = appointmentService.getPatientAppointments(userEmail);
        return ResponseEntity.ok(ApiResponse.success(appointments, "Citas del paciente obtenidas exitosamente"));
    }

    @GetMapping("/doctor-appointments")
    public ResponseEntity<ApiResponse<List<AppointmentDto>>> getDoctorAppointments(@RequestHeader("Authorization") String token) {
        String userEmail = extractEmailFromToken(token);
        List<AppointmentDto> appointments = appointmentService.getDoctorAppointments(userEmail);
        return ResponseEntity.ok(ApiResponse.success(appointments, "Citas del doctor obtenidas exitosamente"));
    }

    @GetMapping("/today")
    public ResponseEntity<ApiResponse<List<AppointmentDto>>> getTodayAppointments(@RequestHeader("Authorization") String token) {
        String userEmail = extractEmailFromToken(token);
        List<AppointmentDto> appointments = appointmentService.getTodayAppointments(userEmail);
        return ResponseEntity.ok(ApiResponse.success(appointments, "Citas de hoy obtenidas exitosamente"));
    }

    @GetMapping("/available-slots")
    public ResponseEntity<ApiResponse<List<AvailableSlotDto>>> getAvailableSlots(
            @RequestParam Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {

        List<AvailableSlotDto> slots = appointmentService.getAvailableSlots(doctorId, date);
        return ResponseEntity.ok(ApiResponse.success(slots, "Slots disponibles obtenidos exitosamente"));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<AppointmentDto>> updateAppointmentStatus(
            @PathVariable Long id,
            @RequestParam AppointmentStatus status,
            @RequestParam(required = false) String notes,
            @RequestHeader("Authorization") String token) {

        String userEmail = extractEmailFromToken(token);
        AppointmentDto appointmentDto = appointmentService.updateAppointmentStatus(id, status, notes);
        return ResponseEntity.ok(ApiResponse.success(appointmentDto, "Estado de cita actualizado exitosamente"));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<String>> cancelAppointment(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {

        String userEmail = extractEmailFromToken(token);
        appointmentService.cancelAppointment(id, userEmail);
        return ResponseEntity.ok(ApiResponse.success(null, "Cita cancelada exitosamente"));
    }

    private String extractEmailFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            String jwt = token.substring(7);
            return jwtService.extractUsername(jwt);
        }
        throw new RuntimeException("Token inválido");
    }
}