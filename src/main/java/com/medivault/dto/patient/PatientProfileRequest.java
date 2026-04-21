package com.medivault.dto.patient;

import com.medivault.model.enums.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class PatientProfileRequest {

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Full name must not exceed 100 characters")
    private String fullName;

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    private Gender gender;

    /**
     * Valid phone number (10–15 digits, optional +)
     */
    @Pattern(
        regexp = "^[+]?[0-9]{10,15}$",
        message = "Phone must be 10–15 digits and may start with +"
    )
    private String phone;

    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;

    /**
     * Valid blood groups only
     */
    @Pattern(
        regexp = "^(A|B|AB|O)[+-]$",
        message = "Invalid blood group (e.g., A+, O-, AB+)"
    )
    private String bloodGroup;
}