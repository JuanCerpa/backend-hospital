package com.backend.hospital.controller;

import com.backend.hospital.dto.*;
import com.backend.hospital.service.JwtService;
import com.backend.hospital.service.MedicalRecordService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {

    @Autowired
    private MedicalRecordService medicalRecordService;

    @Autowired
    private JwtService jwtService;

    @PostMapping
    public ResponseEntity<ApiResponse<MedicalRecordDto>> createMedicalRecord(
            @Valid @RequestBody CreateMedicalRecordRequest request,
            @RequestHeader("Authorization") String token) {

        String userEmail = extractEmailFromToken(token);
        MedicalRecordDto medicalRecordDto = medicalRecordService.createMedicalRecord(request, userEmail);
        return ResponseEntity.ok(ApiResponse.success(medicalRecordDto, "Historia clínica creada exitosamente"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MedicalRecordDto>> getMedicalRecordById(@PathVariable Long id) {
        MedicalRecordDto medicalRecordDto = medicalRecordService.getMedicalRecordById(id);
        return ResponseEntity.ok(ApiResponse.success(medicalRecordDto, "Historia clínica obtenida exitosamente"));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<MedicalRecordDto>>> getPatientMedicalRecords(@PathVariable Long patientId) {
        List<MedicalRecordDto> medicalRecords = medicalRecordService.getPatientMedicalRecords(patientId);
        return ResponseEntity.ok(ApiResponse.success(medicalRecords, "Historias clínicas del paciente obtenidas exitosamente"));
    }

    @GetMapping("/my-records")
    public ResponseEntity<ApiResponse<List<MedicalRecordDto>>> getPatientMedicalRecordsByEmail(@RequestHeader("Authorization") String token) {
        String userEmail = extractEmailFromToken(token);
        List<MedicalRecordDto> medicalRecords = medicalRecordService.getPatientMedicalRecordsByEmail(userEmail);
        return ResponseEntity.ok(ApiResponse.success(medicalRecords, "Mis historias clínicas obtenidas exitosamente"));
    }

    @GetMapping("/doctor-records")
    public ResponseEntity<ApiResponse<List<MedicalRecordDto>>> getDoctorMedicalRecords(@RequestHeader("Authorization") String token) {
        String userEmail = extractEmailFromToken(token);
        List<MedicalRecordDto> medicalRecords = medicalRecordService.getDoctorMedicalRecords(userEmail);
        return ResponseEntity.ok(ApiResponse.success(medicalRecords, "Historias clínicas del doctor obtenidas exitosamente"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MedicalRecordDto>> updateMedicalRecord(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMedicalRecordRequest request,
            @RequestHeader("Authorization") String token) {

        String userEmail = extractEmailFromToken(token);
        MedicalRecordDto medicalRecordDto = medicalRecordService.updateMedicalRecord(id, request, userEmail);
        return ResponseEntity.ok(ApiResponse.success(medicalRecordDto, "Historia clínica actualizada exitosamente"));
    }

    @PostMapping("/{medicalRecordId}/prescriptions")
    public ResponseEntity<ApiResponse<PrescriptionDto>> addPrescription(
            @PathVariable Long medicalRecordId,
            @Valid @RequestBody CreatePrescriptionRequest request,
            @RequestHeader("Authorization") String token) {

        String userEmail = extractEmailFromToken(token);
        PrescriptionDto prescriptionDto = medicalRecordService.addPrescriptionToRecord(medicalRecordId, request, userEmail);
        return ResponseEntity.ok(ApiResponse.success(prescriptionDto, "Prescripción agregada exitosamente"));
    }

    private String extractEmailFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            String jwt = token.substring(7);
            return jwtService.extractUsername(jwt);
        }
        throw new RuntimeException("Token inválido");
    }
}