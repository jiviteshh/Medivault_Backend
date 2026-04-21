package com.medivault.dto.auth;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class RegisterRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 100)
    private final String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
    private final String password;

    @NotBlank(message = "Role is required")
    @Pattern(
        regexp = "^(ROLE_PATIENT|ROLE_DOCTOR)$",
        message = "Role must be ROLE_PATIENT or ROLE_DOCTOR"
    )
    private final String role;

    /** Required only for ROLE_DOCTOR — ICMR Medical Registration ID */
    private final String icmrId;

    @JsonCreator
    public RegisterRequest(
            @JsonProperty("email")    String email,
            @JsonProperty("password") String password,
            @JsonProperty("role")     String role,
            @JsonProperty("icmrId")   String icmrId
    ) {
        this.email    = email;
        this.password = password;
        this.role     = role;
        this.icmrId   = icmrId;
    }
}