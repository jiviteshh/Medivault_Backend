package com.medivault.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.medivault.model.enums.AccessStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "access_requests",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_doctor_patient_record",
                        columnNames = {"doctor_id", "patient_id", "medical_record_id"}
                )
        },
        indexes = {
                @Index(name = "idx_access_status", columnList = "status"),
                @Index(name = "idx_access_requested_at", columnList = "requested_at"),
                @Index(name = "idx_access_doctor", columnList = "doctor_id"),
                @Index(name = "idx_access_patient", columnList = "patient_id"),
                @Index(name = "idx_access_record", columnList = "medical_record_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"doctor", "patient", "medicalRecord"})
public class AccessRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ---------- Doctor requesting access ---------- */

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private DoctorProfile doctor;

    /* ---------- Patient (MAIN TARGET) ---------- */

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private PatientProfile patient;

    /* ---------- Optional specific record ---------- */

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medical_record_id")
    private MedicalRecord medicalRecord;

    /*
       If null → doctor gets access to ALL patient records
       If not null → access limited to specific record
    */

    /* ---------- Reason ---------- */

    @Column(nullable = false, length = 255)
    private String reason;

    /* ---------- Status ---------- */

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccessStatus status;

    /* ---------- Expiry (Future-ready) ---------- */

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    /* ---------- Access Duration Control (Patient-selected) ---------- */

    @Column(name = "access_duration_hours")
    private Integer accessDurationHours;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    /* ---------- Audit ---------- */

    @Column(name = "requested_at", nullable = false, updatable = false)
    private LocalDateTime requestedAt;

    @Column(name = "responded_at")
    private LocalDateTime respondedAt;

    /* ---------- Lifecycle ---------- */

    @PrePersist
    protected void onCreate() {
        this.requestedAt = LocalDateTime.now();

        if (this.status == null) {
            this.status = AccessStatus.PENDING;
        }
    }

    /* ---------- Domain Logic ---------- */

    public void approve() {
        if (!isPending()) {
            throw new IllegalStateException("Only pending requests can be approved");
        }
        this.status = AccessStatus.APPROVED;
        this.respondedAt = LocalDateTime.now();
        this.approvedAt = LocalDateTime.now();
    }

    public void reject() {
        if (!isPending()) {
            throw new IllegalStateException("Only pending requests can be rejected");
        }
        this.status = AccessStatus.REJECTED;
        this.respondedAt = LocalDateTime.now();
    }

    public boolean isPending() {
        return this.status == AccessStatus.PENDING;
    }

    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }
}