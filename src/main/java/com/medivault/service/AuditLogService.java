package com.medivault.service;

import com.medivault.model.AuditLog;
import com.medivault.model.MedicalRecord;
import com.medivault.model.User;
import com.medivault.model.enums.AuditAction;
import com.medivault.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    /* ============================================================
       Core Logger (Single Source)
       ============================================================ */

    public void log(
            User user,
            AuditAction action,
            String description,
            MedicalRecord record
    ) {
        saveLog(user, action, description, record, null);
    }

    public void log(
            User user,
            AuditAction action,
            String description,
            MedicalRecord record,
            String ipAddress
    ) {
        saveLog(user, action, description, record, ipAddress);
    }

    private void saveLog(
            User user,
            AuditAction action,
            String description,
            MedicalRecord record,
            String ipAddress
    ) {

        if (user == null || action == null) {
            return; // fail-safe (never break main flow)
        }

        AuditLog log = AuditLog.builder()
                .user(user)
                .medicalRecord(record)
                .action(action)
                .description(description != null ? description : "")
                .ipAddress(ipAddress)
                .build();

        auditLogRepository.save(log);
    }

    /* ============================================================
       Convenience Methods
       ============================================================ */

    public void logRegister(User user) {
        log(user, AuditAction.REGISTER, "User registered", null);
    }

    public void logLogin(User user) {
        log(user, AuditAction.LOGIN, "User logged in", null);
    }

    public void logLogout(User user) {
        log(user, AuditAction.LOGOUT, "User logged out", null);
    }

    public void logUpdateProfile(User user) {
        log(user, AuditAction.UPDATE_PROFILE, "User updated profile", null);
    }

    public void logRecordUpload(User patient, MedicalRecord record) {
        log(patient, AuditAction.UPLOAD_RECORD, "Uploaded medical record", record);
    }

    public void logRecordDelete(User patient, MedicalRecord record) {
        log(patient, AuditAction.DELETE_RECORD, "Deleted medical record", record);
    }

    public void logAccessRequest(User doctor, MedicalRecord record) {
        log(doctor, AuditAction.REQUEST_ACCESS, "Requested access", record);
    }

    public void logAccessApproved(User patient, MedicalRecord record) {
        log(patient, AuditAction.APPROVE_ACCESS, "Approved access", record);
    }

    public void logAccessRejected(User patient, MedicalRecord record) {
        log(patient, AuditAction.REJECT_ACCESS, "Rejected access", record);
    }

    public void logAccessRevoked(User patient, MedicalRecord record) {
        log(patient, AuditAction.REVOKE_ACCESS, "Revoked access", record);
    }

    public void logRecordView(User doctor, MedicalRecord record) {
        log(doctor, AuditAction.VIEW_RECORD, "Viewed medical record", record);
    }

    public void logDownload(User doctor, MedicalRecord record) {
        log(doctor, AuditAction.DOWNLOAD_RECORD, "Downloaded medical record", record);
    }

    public void logSessionStart(User doctor, MedicalRecord record) {
        log(doctor, AuditAction.START_SESSION, "Session started", record);
    }

    public void logSessionEnd(User doctor, MedicalRecord record) {
        log(doctor, AuditAction.END_SESSION, "Session ended", record);
    }
}