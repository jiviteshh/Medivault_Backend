package com.medivault.repository;

import com.medivault.model.AuditLog;
import com.medivault.model.PatientProfile;
import com.medivault.model.User;
import com.medivault.model.enums.AuditAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    /* ---------- User based ---------- */

    List<AuditLog> findAllByUser(User user);

    Page<AuditLog> findAllByUser(User user, Pageable pageable);

    List<AuditLog> findAllByUserId(Long userId);

    /* ---------- Patient via MedicalRecord ---------- */

    List<AuditLog> findAllByMedicalRecord_Patient(PatientProfile patient);

    /* ---------- Action based (FIXED) ---------- */

    List<AuditLog> findAllByAction(AuditAction action);

    /* ---------- Time based ---------- */

    List<AuditLog> findAllByCreatedAtBetween(
            LocalDateTime start,
            LocalDateTime end
    );

    /* ---------- Cleanup ---------- */

    void deleteByCreatedAtBefore(LocalDateTime time);
}