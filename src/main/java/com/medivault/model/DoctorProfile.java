package com.medivault.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Entity
@Table(
        name = "doctor_profiles",
        indexes = {
                @Index(name = "idx_doctor_user", columnList = "user_id"),
                @Index(name = "idx_doctor_license", columnList = "license_number"),
                @Index(name = "idx_doctor_verified", columnList = "verified")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "user")
public class DoctorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ============================================================
       User Mapping
       ============================================================ */

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    /* ============================================================
       Doctor Details
       ============================================================ */

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, length = 80)
    private String specialization;

    @Column(
            name = "license_number",
            nullable = false,
            unique = true,
            length = 50,
            updatable = false
    )
    private String licenseNumber;

    @Column(name = "hospital_name", length = 150)
    private String hospitalName;

    @Column(length = 15)
    private String phone;

    @Column(nullable = false)
    private boolean verified = false;

    /* ============================================================
       Extended Profile
       ============================================================ */

    @Column(name = "experience_years")
    private Integer experienceYears;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(name = "previous_hospitals", columnDefinition = "TEXT")
    private String previousHospitals;

    /*
        Example:
        "Apollo Hospital, Yashoda Hospital, AIIMS"
    */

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
        sanitize();
        applyDefaults();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        sanitize();
        applyDefaults();
        this.updatedAt = LocalDateTime.now();
    }

    /* ============================================================
       Domain Helpers (VERY USEFUL)
       ============================================================ */

    public String getDisplayName() {
        return buildDisplayName(fullName, specialization, hospitalName);
    }

    public boolean isExperienced() {
        return experienceYears != null && experienceYears >= 5;
    }

    public List<String> getPreviousHospitalsList() {
        if (previousHospitals == null || previousHospitals.isBlank()) {
            return List.of();
        }
        return Arrays.stream(previousHospitals.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    /* ============================================================
       Internal Helpers
       ============================================================ */

    private void sanitize() {
        if (fullName != null) fullName = fullName.trim();
        if (specialization != null) specialization = specialization.trim();
        if (hospitalName != null) hospitalName = hospitalName.trim();
        if (phone != null) phone = phone.trim();
        if (bio != null) bio = bio.trim();
        if (previousHospitals != null) previousHospitals = previousHospitals.trim();
    }

    private void applyDefaults() {

        // Prevent negative experience
        if (experienceYears != null && experienceYears < 0) {
            experienceYears = 0;
        }

        // Normalize phone (remove spaces)
        if (phone != null) {
            phone = phone.replaceAll("\\s+", "");
        }
    }

    private String buildDisplayName(String name, String specialization, String hospital) {

        String safeName = (name != null && !name.isBlank()) ? name : "Doctor";
        String safeSpec = (specialization != null && !specialization.isBlank()) ? specialization : "";
        String safeHospital = (hospital != null && !hospital.isBlank()) ? hospital : "";

        return safeName +
                (safeSpec.isEmpty() ? "" : " — " + safeSpec) +
                (safeHospital.isEmpty() ? "" : " (" + safeHospital + ")");
    }
}