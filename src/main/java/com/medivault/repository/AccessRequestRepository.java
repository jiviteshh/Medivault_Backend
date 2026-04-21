package com.medivault.repository;

import com.medivault.model.AccessRequest;
import com.medivault.model.DoctorProfile;
import com.medivault.model.PatientProfile;
import com.medivault.model.enums.AccessStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccessRequestRepository extends JpaRepository<AccessRequest, Long> {

    /* ---------- Prevent duplicate requests ---------- */

    boolean existsByDoctorAndPatientAndStatus(
            DoctorProfile doctor,
            PatientProfile patient,
            AccessStatus status
    );

    /* ---------- Patient view ---------- */

    List<AccessRequest> findAllByPatient(PatientProfile patient);

    List<AccessRequest> findAllByPatientAndStatus(
            PatientProfile patient,
            AccessStatus status
    );

    /* ---------- Doctor view ---------- */

    List<AccessRequest> findAllByDoctor(DoctorProfile doctor);

    /* ---------- Secure fetch ---------- */

    Optional<AccessRequest> findByIdAndPatient(
            Long id,
            PatientProfile patient
    );

    /* ---------- Access validation ---------- */

    List<AccessRequest> findByDoctorAndPatientAndStatus(
            DoctorProfile doctor,
            PatientProfile patient,
            AccessStatus status
    );
}