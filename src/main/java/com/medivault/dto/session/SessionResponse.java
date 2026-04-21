package com.medivault.dto.session;

import lombok.Getter;

import java.time.Duration;
import java.time.LocalDateTime;

@Getter
public class SessionResponse {

    /**
     * Session ID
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
    private final String patientName;

    /**
     * Time tracking
     */
    private final LocalDateTime startedAt;
    private final LocalDateTime expiresAt;

    /**
     * Derived field (UI helper)
     */
    private final Long expiresInMinutes;

    /**
     * Status
     */
    private final boolean active;

    public SessionResponse(
            Long id,
            Long doctorId,
            String doctorName,
            Long patientId,
            String patientName,
            LocalDateTime startedAt,
            LocalDateTime expiresAt,
            boolean active
    ) {
        this.id = id;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.patientId = patientId;
        this.patientName = patientName;
        this.startedAt = startedAt;
        this.expiresAt = expiresAt;
        this.active = active;

        this.expiresInMinutes = calculateRemainingMinutes(expiresAt);
    }

    /* ============================================================
       Helpers
       ============================================================ */

    private Long calculateRemainingMinutes(LocalDateTime expiresAt) {
        if (expiresAt == null) return null;

        long minutes = Duration.between(LocalDateTime.now(), expiresAt).toMinutes();

        return Math.max(minutes, 0); // prevents negative values
    }
}