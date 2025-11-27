package com.backend.hospital.repository;

import com.backend.hospital.model.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findByMedicalRecordId(Long medicalRecordId);
    List<Prescription> findByMedicineId(Long medicineId);

    @Query("SELECT p FROM Prescription p WHERE p.medicalRecord.patient.id = :patientId")
    List<Prescription> findByPatientId(@Param("patientId") Long patientId);

    @Query("SELECT p FROM Prescription p WHERE p.isDispensed = false")
    List<Prescription> findUndispensedPrescriptions();
}