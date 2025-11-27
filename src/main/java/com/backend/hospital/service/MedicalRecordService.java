package com.backend.hospital.service;

import com.backend.hospital.dto.*;
import com.backend.hospital.model.*;
import com.backend.hospital.model.enums.AppointmentStatus;
import com.backend.hospital.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MedicalRecordService {

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private PatientService patientService;

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private AppointmentService appointmentService;

    public MedicalRecordDto createMedicalRecord(CreateMedicalRecordRequest request, String doctorEmail) {
        Doctor doctor = doctorRepository.findByUserEmail(doctorEmail)
                .orElseThrow(() -> new RuntimeException("Doctor no encontrado"));

        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new RuntimeException("Cita no encontrada"));

        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new RuntimeException("No tienes permiso para crear historial para esta cita");
        }

        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setPatient(appointment.getPatient());
        medicalRecord.setDoctor(doctor);
        medicalRecord.setAppointment(appointment);
        medicalRecord.setVisitDate(LocalDateTime.now());
        medicalRecord.setSymptoms(request.getSymptoms());
        medicalRecord.setDiagnosis(request.getDiagnosis());
        medicalRecord.setTreatment(request.getTreatment());
        medicalRecord.setNotes(request.getNotes());

        if (request.getVitalSigns() != null) {
            VitalSigns vitalSigns = new VitalSigns();
            vitalSigns.setBloodPressure(request.getVitalSigns().getBloodPressure());
            vitalSigns.setHeartRate(request.getVitalSigns().getHeartRate());
            vitalSigns.setTemperature(request.getVitalSigns().getTemperature());
            vitalSigns.setRespiratoryRate(request.getVitalSigns().getRespiratoryRate());
            vitalSigns.setOxygenSaturation(request.getVitalSigns().getOxygenSaturation());
            vitalSigns.setWeight(request.getVitalSigns().getWeight());
            vitalSigns.setHeight(request.getVitalSigns().getHeight());
            vitalSigns.setBmi(request.getVitalSigns().getBmi());
            medicalRecord.setVitalSigns(vitalSigns);
        }

        MedicalRecord savedRecord = medicalRecordRepository.save(medicalRecord);

        if (request.getPrescriptions() != null) {
            for (CreatePrescriptionRequest prescriptionRequest : request.getPrescriptions()) {
                Medicine medicine = medicineRepository.findById(prescriptionRequest.getMedicineId())
                        .orElseThrow(() -> new RuntimeException("Medicamento no encontrado"));

                Prescription prescription = new Prescription();
                prescription.setMedicalRecord(savedRecord);
                prescription.setMedicine(medicine);
                prescription.setDosage(prescriptionRequest.getDosage());
                prescription.setFrequency(prescriptionRequest.getFrequency());
                prescription.setDuration(prescriptionRequest.getDuration());
                prescription.setInstructions(prescriptionRequest.getInstructions());
                prescription.setQuantityPrescribed(prescriptionRequest.getQuantityPrescribed());
                prescription.setCreatedAt(LocalDateTime.now());

                prescriptionRepository.save(prescription);
            }
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);

        return convertToDto(savedRecord);
    }

    public MedicalRecordDto getMedicalRecordById(Long id) {
        MedicalRecord medicalRecord = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Historia clínica no encontrada"));
        return convertToDto(medicalRecord);
    }

    public List<MedicalRecordDto> getPatientMedicalRecords(Long patientId) {
        return medicalRecordRepository.findByPatientId(patientId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<MedicalRecordDto> getPatientMedicalRecordsByEmail(String patientEmail) {
        Patient patient = patientRepository.findByUserEmail(patientEmail)
                .orElseThrow(() -> new RuntimeException("Paciente no encontrado"));

        return medicalRecordRepository.findByPatientId(patient.getId()).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<MedicalRecordDto> getDoctorMedicalRecords(String doctorEmail) {
        Doctor doctor = doctorRepository.findByUserEmail(doctorEmail)
                .orElseThrow(() -> new RuntimeException("Doctor no encontrado"));

        return medicalRecordRepository.findByDoctorId(doctor.getId()).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public MedicalRecordDto updateMedicalRecord(Long id, UpdateMedicalRecordRequest request, String doctorEmail) {
        MedicalRecord medicalRecord = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Historia clínica no encontrada"));

        Doctor doctor = doctorRepository.findByUserEmail(doctorEmail)
                .orElseThrow(() -> new RuntimeException("Doctor no encontrado"));

        if (!medicalRecord.getDoctor().getId().equals(doctor.getId())) {
            throw new RuntimeException("No tienes permiso para modificar este registro");
        }

        medicalRecord.setSymptoms(request.getSymptoms());
        medicalRecord.setDiagnosis(request.getDiagnosis());
        medicalRecord.setTreatment(request.getTreatment());
        medicalRecord.setNotes(request.getNotes());

        if (request.getVitalSigns() != null) {
            VitalSigns vitalSigns = medicalRecord.getVitalSigns();
            if (vitalSigns == null) {
                vitalSigns = new VitalSigns();
            }
            vitalSigns.setBloodPressure(request.getVitalSigns().getBloodPressure());
            vitalSigns.setHeartRate(request.getVitalSigns().getHeartRate());
            vitalSigns.setTemperature(request.getVitalSigns().getTemperature());
            vitalSigns.setRespiratoryRate(request.getVitalSigns().getRespiratoryRate());
            vitalSigns.setOxygenSaturation(request.getVitalSigns().getOxygenSaturation());
            vitalSigns.setWeight(request.getVitalSigns().getWeight());
            vitalSigns.setHeight(request.getVitalSigns().getHeight());
            vitalSigns.setBmi(request.getVitalSigns().getBmi());
            medicalRecord.setVitalSigns(vitalSigns);
        }

        MedicalRecord updatedRecord = medicalRecordRepository.save(medicalRecord);
        return convertToDto(updatedRecord);
    }

    public PrescriptionDto addPrescriptionToRecord(Long medicalRecordId, CreatePrescriptionRequest request, String doctorEmail) {
        MedicalRecord medicalRecord = medicalRecordRepository.findById(medicalRecordId)
                .orElseThrow(() -> new RuntimeException("Historia clínica no encontrada"));

        Doctor doctor = doctorRepository.findByUserEmail(doctorEmail)
                .orElseThrow(() -> new RuntimeException("Doctor no encontrado"));

        if (!medicalRecord.getDoctor().getId().equals(doctor.getId())) {
            throw new RuntimeException("No tienes permiso para agregar prescripciones a este registro");
        }

        Medicine medicine = medicineRepository.findById(request.getMedicineId())
                .orElseThrow(() -> new RuntimeException("Medicamento no encontrado"));

        Prescription prescription = new Prescription();
        prescription.setMedicalRecord(medicalRecord);
        prescription.setMedicine(medicine);
        prescription.setDosage(request.getDosage());
        prescription.setFrequency(request.getFrequency());
        prescription.setDuration(request.getDuration());
        prescription.setInstructions(request.getInstructions());
        prescription.setQuantityPrescribed(request.getQuantityPrescribed());
        prescription.setCreatedAt(LocalDateTime.now());

        Prescription savedPrescription = prescriptionRepository.save(prescription);
        return convertToPrescriptionDto(savedPrescription);
    }

    private MedicalRecordDto convertToDto(MedicalRecord medicalRecord) {
        List<PrescriptionDto> prescriptionDtos = medicalRecord.getPrescriptions().stream()
                .map(this::convertToPrescriptionDto)
                .collect(Collectors.toList());

        List<MedicalExamDto> medicalExamDtos = medicalRecord.getMedicalExams().stream()
                .map(this::convertToMedicalExamDto)
                .collect(Collectors.toList());

        VitalSignsDto vitalSignsDto = null;
        if (medicalRecord.getVitalSigns() != null) {
            VitalSigns vs = medicalRecord.getVitalSigns();
            vitalSignsDto = new VitalSignsDto(
                    vs.getBloodPressure(),
                    vs.getHeartRate(),
                    vs.getTemperature(),
                    vs.getRespiratoryRate(),
                    vs.getOxygenSaturation(),
                    vs.getWeight(),
                    vs.getHeight(),
                    vs.getBmi()
            );
        }

        return new MedicalRecordDto(
                medicalRecord.getId(),
                patientService.convertToDto(medicalRecord.getPatient()),
                doctorService.convertToDto(medicalRecord.getDoctor()),
                appointmentService.convertToDto(medicalRecord.getAppointment()),
                medicalRecord.getVisitDate(),
                medicalRecord.getSymptoms(),
                medicalRecord.getDiagnosis(),
                medicalRecord.getTreatment(),
                medicalRecord.getNotes(),
                vitalSignsDto,
                prescriptionDtos,
                medicalExamDtos,
                medicalRecord.getCreatedAt()
        );
    }

    private PrescriptionDto convertToPrescriptionDto(Prescription prescription) {
        MedicineDto medicineDto = convertToMedicineDto(prescription.getMedicine());

        return new PrescriptionDto(
                prescription.getId(),
                medicineDto,
                prescription.getDosage(),
                prescription.getFrequency(),
                prescription.getDuration(),
                prescription.getInstructions(),
                prescription.getQuantityPrescribed(),
                prescription.getIsDispensed(),
                prescription.getCreatedAt()
        );
    }

    private MedicalExamDto convertToMedicalExamDto(MedicalExam medicalExam) {
        return new MedicalExamDto(
                medicalExam.getId(),
                medicalExam.getExamType(),
                medicalExam.getResults(),
                medicalExam.getNotes(),
                medicalExam.getPerformedDate(),
                medicalExam.getFileUrl(),
                medicalExam.getCreatedAt()
        );
    }

    private MedicineDto convertToMedicineDto(Medicine medicine) {
        return new MedicineDto(
                medicine.getId(),
                medicine.getName(),
                medicine.getGenericName(),
                medicine.getDescription(),
                medicine.getCategory(),
                medicine.getManufacturer(),
                medicine.getStock(),
                medicine.getMinStock(),
                medicine.getPrice(),
                medicine.getExpirationDate(),
                medicine.getRequiresPrescription(),
                medicine.getSideEffects(),
                medicine.getDosageInstructions(),
                medicine.getActive(),
                medicine.getCreatedAt()
        );
    }
}