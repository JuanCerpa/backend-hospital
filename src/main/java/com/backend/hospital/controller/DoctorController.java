package com.backend.hospital.controller;

import com.backend.hospital.dto.*;
import com.backend.hospital.service.DoctorService;
import com.backend.hospital.service.JwtService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private JwtService jwtService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<DoctorDto>> getDoctorProfile(@RequestHeader("Authorization") String token) {
        String userEmail = extractEmailFromToken(token);
        DoctorDto doctorDto = doctorService.getDoctorProfile(userEmail);
        return ResponseEntity.ok(ApiResponse.success(doctorDto, "Perfil de doctor obtenido exitosamente"));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<DoctorDto>> updateDoctorProfile(
            @Valid @RequestBody CreateDoctorRequest updateRequest,
            @RequestHeader("Authorization") String token) {

        String userEmail = extractEmailFromToken(token);
        DoctorDto doctorDto = doctorService.updateDoctorProfile(userEmail, updateRequest);
        return ResponseEntity.ok(ApiResponse.success(doctorDto, "Perfil de doctor actualizado exitosamente"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DoctorDto>>> getAllDoctors() {
        List<DoctorDto> doctors = doctorService.getAllDoctors();
        return ResponseEntity.ok(ApiResponse.success(doctors, "Doctores obtenidos exitosamente"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DoctorDto>> getDoctorById(@PathVariable Long id) {
        DoctorDto doctorDto = doctorService.getDoctorById(id);
        return ResponseEntity.ok(ApiResponse.success(doctorDto, "Doctor obtenido exitosamente"));
    }

    @GetMapping("/specialty/{specialty}")
    public ResponseEntity<ApiResponse<List<DoctorDto>>> getDoctorsBySpecialty(@PathVariable String specialty) {
        List<DoctorDto> doctors = doctorService.getDoctorsBySpecialty(specialty);
        return ResponseEntity.ok(ApiResponse.success(doctors, "Doctores por especialidad obtenidos exitosamente"));
    }

    @GetMapping("/specialties")
    public ResponseEntity<ApiResponse<List<String>>> getAllSpecialties() {
        List<String> specialties = doctorService.getAllSpecialties();
        return ResponseEntity.ok(ApiResponse.success(specialties, "Especialidades obtenidas exitosamente"));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<DoctorDto>>> searchDoctors(@RequestParam String query) {
        List<DoctorDto> doctors = doctorService.searchDoctors(query);
        return ResponseEntity.ok(ApiResponse.success(doctors, "Búsqueda completada exitosamente"));
    }

    private String extractEmailFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            String jwt = token.substring(7);
            return jwtService.extractUsername(jwt);
        }
        throw new RuntimeException("Token inválido");
    }
}