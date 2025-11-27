package com.backend.hospital.service;

import com.backend.hospital.dto.PatientDto;
import com.backend.hospital.dto.CreatePatientRequest;
import com.backend.hospital.model.Patient;
import com.backend.hospital.model.User;
import com.backend.hospital.repository.PatientRepository;
import com.backend.hospital.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class PatientService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    public PatientDto getPatientProfile(String email) {
        Patient patient = patientRepository.findByUserEmail(email)
                .orElseThrow(() -> new RuntimeException("Paciente no encontrado"));
        return convertToDto(patient);
    }

    public PatientDto updatePatientProfile(String email, CreatePatientRequest updateRequest) {
        Optional<Patient> patientOpt = patientRepository.findByUserEmail(email);

        Patient patient;
        if (patientOpt.isPresent()) {
            patient = patientOpt.get();
        } else {
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            patient = new Patient();
            patient.setUser(user);
        }

        patient.setBloodType(updateRequest.getBloodType());
        patient.setInsuranceProvider(updateRequest.getInsuranceProvider());
        patient.setInsurancePolicyNumber(updateRequest.getInsurancePolicyNumber());
        patient.setEmergencyContactName(updateRequest.getEmergencyContactName());
        patient.setEmergencyContactPhone(updateRequest.getEmergencyContactPhone());
        patient.setEmergencyContactRelationship(updateRequest.getEmergencyContactRelationship());
        patient.setAllergies(updateRequest.getAllergies());
        patient.setChronicConditions(updateRequest.getChronicConditions());

        Patient updatedPatient = patientRepository.save(patient);
        return convertToDto(updatedPatient);
    }

    public List<PatientDto> getAllPatients() {
        return patientRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public PatientDto getPatientById(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paciente no encontrado"));
        return convertToDto(patient);
    }

    public List<PatientDto> searchPatients(String search) {
        return patientRepository.searchPatients(search).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Long getTotalPatients() {
        return patientRepository.countTotalPatients();
    }

    PatientDto convertToDto(Patient patient) {
        return new PatientDto(
                patient.getId(),
                userService.convertToDto(patient.getUser()),
                patient.getBloodType(),
                patient.getInsuranceProvider(),
                patient.getInsurancePolicyNumber(),
                patient.getEmergencyContactName(),
                patient.getEmergencyContactPhone(),
                patient.getEmergencyContactRelationship(),
                patient.getAllergies(),
                patient.getChronicConditions()
        );
    }
}