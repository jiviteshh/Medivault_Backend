package com.medivault.dto.access;

import com.medivault.model.enums.AccessStatus;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class AccessRequestDto {

    /**
     * Request ID
     */
    private final Long id;

    /**
     * Doctor info
     */
    private final Long doctorId;
    private final String doctorName;

    /**
     * Patient info
     */
    private final Long patientId;

    /**
     * Optional (MVP → usually null)
     */
    private final Long medicalRecordId;

    /**
     * Request details
     */
    private final String reason;
    private final AccessStatus status;

    /**
     * Audit timestamps
     */
    private final LocalDateTime requestedAt;
    private final LocalDateTime respondedAt;

    /**
     * Access duration control (patient-selected)
     */
    private final Integer accessDurationHours;
    private final LocalDateTime expiresAt;

    public AccessRequestDto(
            Long id,
            Long doctorId,
            String doctorName,
            Long patientId,
            Long medicalRecordId,
            String reason,
            AccessStatus status,
            LocalDateTime requestedAt,
            LocalDateTime respondedAt,
            Integer accessDurationHours,
            LocalDateTime expiresAt
    ) {
        this.id = id;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.patientId = patientId;
        this.medicalRecordId = medicalRecordId;
        this.reason = reason;
        this.status = status;
        this.requestedAt = requestedAt;
        this.respondedAt = respondedAt;
        this.accessDurationHours = accessDurationHours;
        this.expiresAt = expiresAt;
    }
}