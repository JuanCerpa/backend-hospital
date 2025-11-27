package com.backend.hospital.service;

import com.backend.hospital.dto.*;
import com.backend.hospital.model.Appointment;
import com.backend.hospital.model.Doctor;
import com.backend.hospital.model.Patient;
import com.backend.hospital.model.enums.AppointmentStatus;
import com.backend.hospital.repository.AppointmentRepository;
import com.backend.hospital.repository.DoctorRepository;
import com.backend.hospital.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientService patientService;

    @Autowired
    private DoctorService doctorService;

    public AppointmentDto createAppointment(CreateAppointmentRequest request, String patientEmail) {
        Patient patient = patientRepository.findByUserEmail(patientEmail)
                .orElseThrow(() -> new RuntimeException("Paciente no encontrado"));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor no encontrado"));

        LocalDateTime endTime = request.getAppointmentDate().plusHours(1);
        List<Appointment> conflictingAppointments = appointmentRepository.findConflictingAppointments(
                doctor.getId(), request.getAppointmentDate(), endTime);

        if (!conflictingAppointments.isEmpty()) {
            throw new RuntimeException("El doctor no está disponible en ese horario");
        }

        Appointment appointment = new Appointment();
        appointment.setAppointmentNumber(generateAppointmentNumber());
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setEndTime(endTime);
        appointment.setType(request.getType());
        appointment.setReason(request.getReason());
        appointment.setSymptoms(request.getSymptoms());
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setCreatedAt(LocalDateTime.now());

        Appointment savedAppointment = appointmentRepository.save(appointment);
        return convertToDto(savedAppointment);
    }

    public AppointmentDto getAppointmentById(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada"));
        return convertToDto(appointment);
    }

    public List<AppointmentDto> getPatientAppointments(String patientEmail) {
        Patient patient = patientRepository.findByUserEmail(patientEmail)
                .orElseThrow(() -> new RuntimeException("Paciente no encontrado"));

        return appointmentRepository.findByPatientId(patient.getId()).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<AppointmentDto> getDoctorAppointments(String doctorEmail) {
        Doctor doctor = doctorRepository.findByUserEmail(doctorEmail)
                .orElseThrow(() -> new RuntimeException("Doctor no encontrado"));

        return appointmentRepository.findByDoctorId(doctor.getId()).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<AppointmentDto> getTodayAppointments(String doctorEmail) {
        Doctor doctor = doctorRepository.findByUserEmail(doctorEmail)
                .orElseThrow(() -> new RuntimeException("Doctor no encontrado"));

        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfDay = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);

        return appointmentRepository.findByDoctorAndDateRange(doctor.getId(), startOfDay, endOfDay).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public AppointmentDto updateAppointmentStatus(Long id, AppointmentStatus status, String notes) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada"));

        appointment.setStatus(status);
        appointment.setNotes(notes);

        Appointment updatedAppointment = appointmentRepository.save(appointment);
        return convertToDto(updatedAppointment);
    }

    public void cancelAppointment(Long id, String patientEmail) {
        Patient patient = patientRepository.findByUserEmail(patientEmail)
                .orElseThrow(() -> new RuntimeException("Paciente no encontrado"));

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada"));

        if (!appointment.getPatient().getId().equals(patient.getId())) {
            throw new RuntimeException("No tienes permiso para cancelar esta cita");
        }

        if (appointment.getStatus() == AppointmentStatus.COMPLETED ||
                appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new RuntimeException("No se puede cancelar una cita " + appointment.getStatus());
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
    }

    public List<AvailableSlotDto> getAvailableSlots(Long doctorId, LocalDateTime date) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor no encontrado"));

        LocalDateTime startOfDay = date.withHour(9).withMinute(0).withSecond(0);
        LocalDateTime endOfDay = date.withHour(17).withMinute(0).withSecond(0);

        List<Appointment> existingAppointments = appointmentRepository.findByDoctorAndDateRange(
                doctorId, startOfDay, endOfDay);

        List<AvailableSlotDto> availableSlots = generateTimeSlots(startOfDay, endOfDay, 30).stream()
                .map(slot -> {
                    boolean available = existingAppointments.stream()
                            .noneMatch(apt -> isTimeOverlap(apt.getAppointmentDate(), apt.getEndTime(), slot, slot.plusMinutes(30)));

                    return new AvailableSlotDto(slot, slot.plusMinutes(30), doctorService.convertToDto(doctor), available);
                })
                .collect(Collectors.toList());

        return availableSlots;
    }

    public Long getAppointmentCountByStatus(AppointmentStatus status) {
        return appointmentRepository.countByStatus(status);
    }

    private String generateAppointmentNumber() {
        return "APT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private List<LocalDateTime> generateTimeSlots(LocalDateTime start, LocalDateTime end, int intervalMinutes) {
        List<LocalDateTime> slots = new java.util.ArrayList<>();
        LocalDateTime current = start;

        while (current.isBefore(end)) {
            slots.add(current);
            current = current.plusMinutes(intervalMinutes);
        }

        return slots;
    }

    private boolean isTimeOverlap(LocalDateTime start1, LocalDateTime end1, LocalDateTime start2, LocalDateTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    AppointmentDto convertToDto(Appointment appointment) {
        return new AppointmentDto(
                appointment.getId(),
                appointment.getAppointmentNumber(),
                patientService.convertToDto(appointment.getPatient()),
                doctorService.convertToDto(appointment.getDoctor()),
                appointment.getAppointmentDate(),
                appointment.getEndTime(),
                appointment.getStatus(),
                appointment.getType(),
                appointment.getReason(),
                appointment.getSymptoms(),
                appointment.getNotes(),
                appointment.getCreatedAt()
        );
    }
}