package com.backend.hospital.controller;

import com.backend.hospital.dto.*;
import com.backend.hospital.service.JwtService;
import com.backend.hospital.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    @Autowired
    private PatientService patientService;

    @Autowired
    private JwtService jwtService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<PatientDto>> getPatientProfile(@RequestHeader("Authorization") String token) {
        String userEmail = extractEmailFromToken(token);
        PatientDto patientDto = patientService.getPatientProfile(userEmail);
        return ResponseEntity.ok(ApiResponse.success(patientDto, "Perfil de paciente obtenido exitosamente"));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<PatientDto>> updatePatientProfile(
            @Valid @RequestBody CreatePatientRequest updateRequest,
            @RequestHeader("Authorization") String token) {

        String userEmail = extractEmailFromToken(token);
        PatientDto patientDto = patientService.updatePatientProfile(userEmail, updateRequest);
        return ResponseEntity.ok(ApiResponse.success(patientDto, "Perfil de paciente actualizado exitosamente"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PatientDto>>> getAllPatients() {
        List<PatientDto> patients = patientService.getAllPatients();
        return ResponseEntity.ok(ApiResponse.success(patients, "Pacientes obtenidos exitosamente"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PatientDto>> getPatientById(@PathVariable Long id) {
        PatientDto patientDto = patientService.getPatientById(id);
        return ResponseEntity.ok(ApiResponse.success(patientDto, "Paciente obtenido exitosamente"));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<PatientDto>>> searchPatients(@RequestParam String query) {
        List<PatientDto> patients = patientService.searchPatients(query);
        return ResponseEntity.ok(ApiResponse.success(patients, "Búsqueda completada exitosamente"));
    }

    private String extractEmailFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            String jwt = token.substring(7);
            return jwtService.extractUsername(jwt);
        }
        throw new RuntimeException("Token inválido");
    }
}