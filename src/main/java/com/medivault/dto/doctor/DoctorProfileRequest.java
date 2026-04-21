package com.medivault.dto.doctor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DoctorProfileRequest {

    @NotBlank(message = "Full name is required")
    @Size(max = 100)
    private String fullName;

    @NotBlank(message = "Specialization is required")
    @Size(max = 80)
    private String specialization;

    @NotBlank(message = "License number is required")
    @Size(max = 50)
    private String licenseNumber;

    @Size(max = 150)
    private String hospitalName;

    @Size(max = 15)
    private String phone;

    /* ============================
       NEW FIELDS (ADD THESE)
       ============================ */

    private Integer experienceYears;

    @Size(max = 500)
    private String bio;

    private String previousHospitals;
}