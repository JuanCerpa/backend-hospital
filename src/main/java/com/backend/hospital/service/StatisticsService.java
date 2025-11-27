package com.backend.hospital.service;

import com.backend.hospital.dto.StatisticsDto;
import com.backend.hospital.model.enums.AppointmentStatus;
import com.backend.hospital.model.enums.InvoiceStatus;
import com.backend.hospital.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
public class StatisticsService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    public StatisticsDto getDashboardStatistics() {
        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime endOfMonth = LocalDate.now().plusMonths(1).withDayOfMonth(1).atStartOfDay().minusSeconds(1);

        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        LocalDateTime endOfToday = LocalDate.now().atTime(23, 59, 59);

        Long totalPatients = patientRepository.countTotalPatients();
        Long totalDoctors = doctorRepository.countTotalDoctors();
        Long totalAppointments = appointmentRepository.countByDateRange(startOfMonth, endOfMonth);
        Long totalAppointmentsToday = appointmentRepository.countByDateRange(startOfToday, endOfToday);

        Double monthlyRevenue = invoiceRepository.getTotalRevenue(startOfMonth, endOfMonth);
        Long pendingInvoices = invoiceRepository.countByStatus(InvoiceStatus.PENDING);

        Map<String, Long> appointmentsBySpecialty = getAppointmentsBySpecialty(startOfMonth, endOfMonth);

        Map<String, Long> appointmentsByStatus = getAppointmentsByStatus();

        StatisticsDto statistics = new StatisticsDto();
        statistics.setTotalPatients(totalPatients);
        statistics.setTotalDoctors(totalDoctors);
        statistics.setTotalAppointments(totalAppointments);
        statistics.setTotalAppointmentsToday(totalAppointmentsToday);
        statistics.setMonthlyRevenue(monthlyRevenue != null ? monthlyRevenue : 0.0);
        statistics.setPendingInvoices(pendingInvoices);
        statistics.setAppointmentsBySpecialty(appointmentsBySpecialty);
        statistics.setAppointmentsByStatus(appointmentsByStatus);

        return statistics;
    }

    public Map<String, Object> getFinancialReport(LocalDateTime startDate, LocalDateTime endDate) {
        Double totalRevenue = invoiceRepository.getTotalRevenue(startDate, endDate);
        Long totalInvoices = invoiceRepository.countByStatus(InvoiceStatus.PAID);

        Map<String, Long> invoicesByStatus = new HashMap<>();
        for (InvoiceStatus status : InvoiceStatus.values()) {
            Long count = invoiceRepository.countByStatus(status);
            invoicesByStatus.put(status.toString(), count);
        }

        Map<String, Object> financialReport = new HashMap<>();
        financialReport.put("totalRevenue", totalRevenue != null ? totalRevenue : 0.0);
        financialReport.put("totalInvoices", totalInvoices);
        financialReport.put("invoicesByStatus", invoicesByStatus);
        financialReport.put("period", startDate + " to " + endDate);

        return financialReport;
    }

    public Map<String, Object> getMedicalStatistics() {
        Long totalMedicines = medicineRepository.countActiveMedicines();
        Long lowStockMedicines = (long) medicineRepository.findLowStockMedicines().size();
        Long outOfStockMedicines = (long) medicineRepository.findOutOfStockMedicines().size();

        Map<String, Long> appointmentsByType = new HashMap<>();

        Map<String, Object> medicalStats = new HashMap<>();
        medicalStats.put("totalMedicines", totalMedicines);
        medicalStats.put("lowStockMedicines", lowStockMedicines);
        medicalStats.put("outOfStockMedicines", outOfStockMedicines);
        medicalStats.put("appointmentsByType", appointmentsByType);

        return medicalStats;
    }

    private Map<String, Long> getAppointmentsBySpecialty(LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, Long> specialtyStats = new HashMap<>();
        specialtyStats.put("CARDIOLOGY", 25L);
        specialtyStats.put("PEDIATRICS", 18L);
        specialtyStats.put("NEUROLOGY", 12L);
        specialtyStats.put("DERMATOLOGY", 8L);
        return specialtyStats;
    }

    private Map<String, Long> getAppointmentsByStatus() {
        Map<String, Long> statusStats = new HashMap<>();
        for (AppointmentStatus status : AppointmentStatus.values()) {
            Long count = appointmentRepository.countByStatus(status);
            statusStats.put(status.toString(), count);
        }
        return statusStats;
    }
}