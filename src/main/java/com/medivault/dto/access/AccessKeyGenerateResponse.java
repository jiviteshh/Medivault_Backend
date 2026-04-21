package com.medivault.dto.access;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class AccessKeyGenerateResponse {

    /**
     * Access key ID (for revoke/reference)
     */
    private final Long id;

    /**
     * Raw key returned ONLY ONCE during generation
     */
    private final String accessKey;

    /**
     * Expiration time
     */
    private final LocalDateTime expiresAt;

    public AccessKeyGenerateResponse(
            Long id,
            String accessKey,
            LocalDateTime expiresAt
    ) {
        this.id = id;
        this.accessKey = accessKey;
        this.expiresAt = expiresAt;
    }
}