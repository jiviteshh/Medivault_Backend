package com.medivault.dto.access;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class AccessKeyResponse {

    /**
     * Access key ID
     */
    private final Long id;

    /**
     * Linked request
     */
    private final Long accessRequestId;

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
     * Lifecycle
     */
    private final LocalDateTime createdAt;
    private final LocalDateTime expiresAt;

    /**
     * Status
     */
    private final boolean revoked;

    public AccessKeyResponse(
            Long id,
            Long accessRequestId,
            Long doctorId,
            String doctorName,
            Long patientId,
            LocalDateTime createdAt,
            LocalDateTime expiresAt,
            boolean revoked
    ) {
        this.id = id;
        this.accessRequestId = accessRequestId;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.patientId = patientId;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.revoked = revoked;
    }
}