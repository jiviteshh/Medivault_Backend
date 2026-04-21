package com.medivault.dto.auth;

import lombok.Getter;

@Getter
public class JwtResponse {

    /** JWT access token */
    private final String accessToken;

    /** Token type (always Bearer) */
    private final String tokenType;

    /** Logged-in user ID */
    private final Long userId;

    /** Role (ROLE_PATIENT / ROLE_DOCTOR / ROLE_ADMIN) */
    private final String role;

    /**
     * Approval status for doctor accounts.
     * PENDING  → awaiting admin approval
     * APPROVED → full access granted
     * REJECTED → access denied
     */
    private final String status;

    public JwtResponse(
            String accessToken,
            Long userId,
            String role,
            String status
    ) {
        this.accessToken = accessToken;
        this.tokenType   = "Bearer";
        this.userId      = userId;
        this.role        = role;
        this.status      = status;
    }
}