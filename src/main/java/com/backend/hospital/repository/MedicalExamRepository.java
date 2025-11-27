package com.backend.hospital.repository;


import com.backend.hospital.model.MedicalExam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicalExamRepository extends JpaRepository<MedicalExam, Long> {
    List<MedicalExam> findByMedicalRecordId(Long medicalRecordId);

    @Query("SELECT me FROM MedicalExam me WHERE me.medicalRecord.patient.id = :patientId")
    List<MedicalExam> findByPatientId(@Param("patientId") Long patientId);

    @Query("SELECT me FROM MedicalExam me WHERE me.examType = :examType")
    List<MedicalExam> findByExamType(@Param("examType") String examType);
}