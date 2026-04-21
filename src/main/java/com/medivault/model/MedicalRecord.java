package com.medivault.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "medical_records",
        indexes = {
                @Index(name = "idx_record_patient", columnList = "patient_id"),
                @Index(name = "idx_record_doctor", columnList = "doctor_id"),
                @Index(name = "idx_record_active", columnList = "active"),
                @Index(name = "idx_record_visit", columnList = "visit_date")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"patient", "doctor"})
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ============================================================
       Ownership
       ============================================================ */

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private PatientProfile patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private DoctorProfile doctor;

    /* ============================================================
       Hospital Context (VERY IMPORTANT)
       ============================================================ */

    @Column(name = "hospital_name", length = 150)
    private String hospitalName;

    @Column(name = "visit_date", nullable = false)
    private LocalDateTime visitDate;

    /* ============================================================
       Structured Medical Data (CORE UPGRADE)
       ============================================================ */

    @Column(name = "symptoms", columnDefinition = "TEXT")
    private String symptoms;

    @Column(name = "doctor_summary", columnDefinition = "TEXT")
    private String doctorSummary;

    @Column(name = "medicines", columnDefinition = "TEXT")
    private String medicines;

    /* ============================================================
       File Storage (Multiple Files Support via JSON or list handling)
       ============================================================ */

    // Store multiple S3 keys as comma-separated or JSON string (simple MVP)
    @Column(name = "test_reports", columnDefinition = "TEXT")
    private String testReports;

    /*
        Example:
        [
          "reports/blood-test.pdf",
          "reports/xray.png"
        ]
    */

    /* ============================================================
       Legacy / Optional Metadata (kept for compatibility)
       ============================================================ */

    @Column(name = "record_type", length = 100)
    private String recordType;

    @Column(length = 255)
    private String description;

    /* ============================================================
       Soft Delete
       ============================================================ */

    @Column(nullable = false)
    private boolean active = true;

    public void deactivate() {
        this.active = false;
    }

    /* ============================================================
       Audit Fields
       ============================================================ */

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /* ============================================================
       Lifecycle Hooks
       ============================================================ */

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;

        if (this.visitDate == null) {
            this.visitDate = this.createdAt;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}