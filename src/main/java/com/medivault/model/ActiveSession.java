package com.medivault.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "active_sessions",
        indexes = {
                @Index(name = "idx_session_doctor", columnList = "doctor_id"),
                @Index(name = "idx_session_patient", columnList = "patient_id"),
                @Index(name = "idx_session_active", columnList = "active"),
                @Index(name = "idx_session_expires", columnList = "expires_at"),
                @Index(name = "idx_session_access_key", columnList = "access_key_id", unique = true)
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"doctor", "patient", "accessKey"})
public class ActiveSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ---------- Doctor accessing ---------- */

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private DoctorProfile doctor;

    /* ---------- Patient being accessed (IMPORTANT FIX) ---------- */

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private PatientProfile patient;

    /* ---------- Access Key ---------- */

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "access_key_id", nullable = false, unique = true)
    private AccessKey accessKey;

    /* ---------- Session Control ---------- */

    @Column(name = "started_at", nullable = false, updatable = false)
    private LocalDateTime startedAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    /* ---------- Lifecycle ---------- */

    @PrePersist
    protected void onCreate() {
        this.startedAt = LocalDateTime.now();
    }

    /* ---------- Domain Logic ---------- */

    public void endSession() {
        if (!this.active) {
            return;
        }
        this.active = false;
        this.endedAt = LocalDateTime.now();
    }

    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isActiveAndValid() {
        return active && !isExpired();
    }
}