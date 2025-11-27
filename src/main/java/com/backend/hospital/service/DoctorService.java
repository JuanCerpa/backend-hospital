package com.backend.hospital.service;

import com.backend.hospital.dto.DoctorDto;
import com.backend.hospital.dto.CreateDoctorRequest;
import com.backend.hospital.model.Doctor;
import com.backend.hospital.model.User;
import com.backend.hospital.repository.DoctorRepository;
import com.backend.hospital.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    public DoctorDto getDoctorProfile(String email) {
        Doctor doctor = doctorRepository.findByUserEmail(email)
                .orElseThrow(() -> new RuntimeException("Doctor no encontrado"));
        return convertToDto(doctor);
    }

    public DoctorDto updateDoctorProfile(String email, CreateDoctorRequest updateRequest) {
        Doctor doctor = doctorRepository.findByUserEmail(email)
                .orElseThrow(() -> new RuntimeException("Doctor no encontrado"));

        doctor.setSpecialty(updateRequest.getSpecialty());
        doctor.setConsultationFee(updateRequest.getConsultationFee());
        doctor.setYearsExperience(updateRequest.getYearsExperience());
        doctor.setEducation(updateRequest.getEducation());
        doctor.setWorkSchedule(updateRequest.getWorkSchedule());

        Doctor updatedDoctor = doctorRepository.save(doctor);
        return convertToDto(updatedDoctor);
    }

    public List<DoctorDto> getAllDoctors() {
        return doctorRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public DoctorDto getDoctorById(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor no encontrado"));
        return convertToDto(doctor);
    }

    public List<DoctorDto> getDoctorsBySpecialty(String specialty) {
        return doctorRepository.findBySpecialty(specialty).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<String> getAllSpecialties() {
        return doctorRepository.findAllSpecialties();
    }

    public List<DoctorDto> searchDoctors(String search) {
        return doctorRepository.searchDoctors(search).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Long getTotalDoctors() {
        return doctorRepository.countTotalDoctors();
    }

    DoctorDto convertToDto(Doctor doctor) {
        return new DoctorDto(
                doctor.getId(),
                userService.convertToDto(doctor.getUser()),
                doctor.getSpecialty(),
                doctor.getLicenseNumber(),
                doctor.getConsultationFee(),
                doctor.getYearsExperience(),
                doctor.getEducation(),
                doctor.getWorkSchedule(),
                doctor.getRating(),
                doctor.getTotalReviews()
        );
    }
}