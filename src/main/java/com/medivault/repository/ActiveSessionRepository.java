package com.medivault.repository;

import com.medivault.model.AccessKey;
import com.medivault.model.ActiveSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ActiveSessionRepository extends JpaRepository<ActiveSession, Long> {

    /* ---------- AccessKey ---------- */

    Optional<ActiveSession> findByAccessKeyAndActiveTrue(AccessKey accessKey);

    boolean existsByAccessKeyAndActiveTrue(AccessKey accessKey);

    /* ---------- Doctor + Patient ---------- */

    Optional<ActiveSession> findByDoctor_IdAndPatient_IdAndActiveTrueAndExpiresAtAfter(
            Long doctorId,
            Long patientId,
            LocalDateTime now
    );

    boolean existsByDoctor_IdAndPatient_IdAndActiveTrue(
            Long doctorId,
            Long patientId
    );

    /* ---------- Patient sessions ---------- */

    List<ActiveSession> findAllByPatient_User_IdAndActiveTrue(Long patientUserId);

    /* ---------- Doctor sessions ---------- */

    List<ActiveSession> findAllByDoctor_User_IdAndActiveTrue(Long doctorUserId);

    /* ---------- Expired ---------- */

    List<ActiveSession> findAllByActiveTrueAndExpiresAtBefore(LocalDateTime time);

    void deleteByExpiresAtBefore(LocalDateTime time);
}