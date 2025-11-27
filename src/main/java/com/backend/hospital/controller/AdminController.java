package com.backend.hospital.controller;

import com.backend.hospital.dto.*;
import com.backend.hospital.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private MedicineService medicineService;

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<StatisticsDto>> getDashboardStatistics() {
        StatisticsDto statistics = statisticsService.getDashboardStatistics();
        return ResponseEntity.ok(ApiResponse.success(statistics, "Estadísticas del dashboard obtenidas exitosamente"));
    }

    @GetMapping("/financial-report")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getFinancialReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        Map<String, Object> financialReport = statisticsService.getFinancialReport(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(financialReport, "Reporte financiero obtenido exitosamente"));
    }

    @GetMapping("/medical-statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMedicalStatistics() {
        Map<String, Object> medicalStats = statisticsService.getMedicalStatistics();
        return ResponseEntity.ok(ApiResponse.success(medicalStats, "Estadísticas médicas obtenidas exitosamente"));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserDto>>> getAllUsers() {
        List<UserDto> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users, "Todos los usuarios obtenidos exitosamente"));
    }

    @GetMapping("/patients")
    public ResponseEntity<ApiResponse<List<PatientDto>>> getAllPatients() {
        List<PatientDto> patients = patientService.getAllPatients();
        return ResponseEntity.ok(ApiResponse.success(patients, "Todos los pacientes obtenidos exitosamente"));
    }

    @GetMapping("/patients/count")
    public ResponseEntity<ApiResponse<Long>> getTotalPatients() {
        Long count = patientService.getTotalPatients();
        return ResponseEntity.ok(ApiResponse.success(count, "Total de pacientes obtenido exitosamente"));
    }

    @GetMapping("/doctors")
    public ResponseEntity<ApiResponse<List<DoctorDto>>> getAllDoctors() {
        List<DoctorDto> doctors = doctorService.getAllDoctors();
        return ResponseEntity.ok(ApiResponse.success(doctors, "Todos los doctores obtenidos exitosamente"));
    }

    @GetMapping("/doctors/count")
    public ResponseEntity<ApiResponse<Long>> getTotalDoctors() {
        Long count = doctorService.getTotalDoctors();
        return ResponseEntity.ok(ApiResponse.success(count, "Total de doctores obtenido exitosamente"));
    }

    @PostMapping("/doctors")
    public ResponseEntity<ApiResponse<DoctorDto>> createDoctor(@RequestBody CreateDoctorRequest request) {
        return ResponseEntity.ok(ApiResponse.success(null, "Doctor creado exitosamente"));
    }

    @GetMapping("/medicines/count")
    public ResponseEntity<ApiResponse<Long>> getTotalMedicines() {
        Long count = medicineService.getTotalMedicines();
        return ResponseEntity.ok(ApiResponse.success(count, "Total de medicamentos obtenido exitosamente"));
    }

    @GetMapping("/appointments/count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getAppointmentCounts() {
        Map<String, Long> counts = Map.of(
                "total", appointmentService.getAppointmentCountByStatus(null),
                "scheduled", appointmentService.getAppointmentCountByStatus(com.backend.hospital.model.enums.AppointmentStatus.SCHEDULED),
                "completed", appointmentService.getAppointmentCountByStatus(com.backend.hospital.model.enums.AppointmentStatus.COMPLETED)
        );
        return ResponseEntity.ok(ApiResponse.success(counts, "Conteo de citas obtenido exitosamente"));
    }

    @GetMapping("/invoices/count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getInvoiceCounts() {
        Map<String, Long> counts = Map.of(
                "pending", invoiceService.getInvoiceCountByStatus(com.backend.hospital.model.enums.InvoiceStatus.PENDING),
                "paid", invoiceService.getInvoiceCountByStatus(com.backend.hospital.model.enums.InvoiceStatus.PAID),
                "overdue", invoiceService.getInvoiceCountByStatus(com.backend.hospital.model.enums.InvoiceStatus.OVERDUE)
        );
        return ResponseEntity.ok(ApiResponse.success(counts, "Conteo de facturas obtenido exitosamente"));
    }

    @GetMapping("/revenue")
    public ResponseEntity<ApiResponse<Double>> getTotalRevenue(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        Double revenue = invoiceService.getTotalRevenue(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(revenue, "Ingresos totales obtenidos exitosamente"));
    }
}