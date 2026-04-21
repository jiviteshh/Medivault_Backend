package com.medivault.dto.doctor;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class DoctorProfileResponse {

    /**
     * Doctor ID
     */
    private final Long id;

    /**
     * Basic info
     */
    private final String fullName;
    private final String specialization;

    /**
     * Professional details
     */
    private final String licenseNumber;
    private final String hospitalName;
    private final String phone;

    /**
     * Extended profile (for UI)
     */
    private final Integer experienceYears;
    private final String bio;

    /**
     * Computed display name (UI helper)
     */
    private final String displayName;

    /**
     * Verification
     */
    private final boolean verified;

    /**
     * Audit
     */
    private final LocalDateTime createdAt;

    public DoctorProfileResponse(
            Long id,
            String fullName,
            String specialization,
            String licenseNumber,
            String hospitalName,
            String phone,
            Integer experienceYears,
            String bio,
            boolean verified,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.fullName = fullName;
        this.specialization = specialization;
        this.licenseNumber = licenseNumber;
        this.hospitalName = hospitalName;
        this.phone = phone;
        this.experienceYears = experienceYears;
        this.bio = bio;
        this.verified = verified;
        this.createdAt = createdAt;

        // ✅ Derived field
        this.displayName = buildDisplayName(fullName, specialization, hospitalName);
    }

    private String buildDisplayName(String name, String specialization, String hospital) {

        String safeName = name != null ? name : "Doctor";
        String safeSpec = specialization != null ? specialization : "";
        String safeHospital = hospital != null ? hospital : "";

        return safeName +
                (safeSpec.isEmpty() ? "" : " — " + safeSpec) +
                (safeHospital.isEmpty() ? "" : " (" + safeHospital + ")");
    }
}