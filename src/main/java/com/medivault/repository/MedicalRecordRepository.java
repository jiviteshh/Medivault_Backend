package com.medivault.repository;

import com.medivault.model.MedicalRecord;
import com.medivault.model.PatientProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    /* ---------- Patient-owned records ---------- */

    List<MedicalRecord> findAllByPatient(PatientProfile patient);

    List<MedicalRecord> findAllByPatientAndActiveTrue(PatientProfile patient);

    Page<MedicalRecord> findAllByPatientAndActiveTrue(
            PatientProfile patient,
            Pageable pageable
    );

    Optional<MedicalRecord> findByIdAndPatient(Long id, PatientProfile patient);

    Optional<MedicalRecord> findByIdAndPatientAndActiveTrue(
            Long id,
            PatientProfile patient
    );

    /* ---------- Patient lookup via userId ---------- */

    List<MedicalRecord> findAllByPatientUserIdAndActiveTrue(Long patientUserId);
}