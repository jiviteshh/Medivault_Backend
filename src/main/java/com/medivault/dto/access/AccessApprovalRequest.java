package com.medivault.dto.access;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccessApprovalRequest {
    
    /* ============================================================
       Option 1: Duration in hours
       ============================================================ */
    @Min(value = 1, message = "Duration must be at least 1 hour")
    @Max(value = 168, message = "Duration cannot exceed 7 days (168 hours)")
    private Integer durationHours;
    
    /* ============================================================
       Option 2: Predefined durations
       ============================================================ */
    @Pattern(
        regexp = "6_HOURS|12_HOURS|24_HOURS|48_HOURS",
        message = "Must be one of: 6_HOURS, 12_HOURS, 24_HOURS, 48_HOURS"
    )
    private String accessDuration;
    
    /* ============================================================
       Option 3: Custom expiration time
       ============================================================ */
    @FutureOrPresent(message = "Expiration must be in future")
    private LocalDateTime expiresAt;
    
    /* ============================================================
       Optional: Approval notes from patient
       ============================================================ */
    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String approvalNotes;
}
