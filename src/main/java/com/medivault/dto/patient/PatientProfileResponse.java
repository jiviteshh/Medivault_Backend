package com.medivault.dto.patient;

import com.medivault.model.enums.Gender;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

@Getter
public class PatientProfileResponse {

    /**
     * Patient ID
     */
    private final Long id;

    /**
     * Basic info
     */
    private final String fullName;
    private final LocalDate dateOfBirth;
    private final Integer age;

    private final Gender gender;

    /**
     * Contact
     */
    private final String phone;
    private final String address;

    /**
     * Medical identity
     */
    private final String bloodGroup;

    /**
     * UI helper
     */
    private final String displayName;

    /**
     * Audit
     */
    private final LocalDateTime createdAt;

    public PatientProfileResponse(
            Long id,
            String fullName,
            LocalDate dateOfBirth,
            Gender gender,
            String phone,
            String address,
            String bloodGroup,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.fullName = fullName;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.phone = phone;
        this.address = address;
        this.bloodGroup = bloodGroup;
        this.createdAt = createdAt;

        // ✅ Derived fields
        this.age = calculateAge(dateOfBirth);
        this.displayName = buildDisplayName(fullName, bloodGroup);
    }

    /* ============================================================
       Helpers
       ============================================================ */

    private Integer calculateAge(LocalDate dob) {
        if (dob == null) return null;

        int years = Period.between(dob, LocalDate.now()).getYears();

        return Math.max(years, 0); // ✅ prevents negative age
    }

    private String buildDisplayName(String name, String bloodGroup) {

        String safeName = (name != null && !name.isBlank()) ? name : "Patient";

        if (bloodGroup == null || bloodGroup.isBlank()) {
            return safeName;
        }

        return safeName + " (" + bloodGroup + ")";
    }
}