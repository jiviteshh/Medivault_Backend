package com.medivault.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "access_keys",
        indexes = {
                @Index(name = "idx_access_key_encrypted", columnList = "encrypted_key", unique = true),
                @Index(name = "idx_access_key_expires", columnList = "expires_at"),
                @Index(name = "idx_access_key_revoked", columnList = "revoked")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "accessRequest")
public class AccessKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ---------- Linked Approved Access Request ---------- */

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "access_request_id", nullable = false, unique = true)
    private AccessRequest accessRequest;

    /* ---------- Encrypted Key ---------- */

    @Column(name = "encrypted_key", nullable = false, unique = true, length = 255)
    private String encryptedKey;

    /* ---------- Time Control ---------- */

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    /* ---------- Usage Control (NEW) ---------- */

    @Column(name = "used", nullable = false)
    private boolean used = false;

    @Column(name = "usage_count", nullable = false)
    private int usageCount = 0;

    @Column(name = "max_usage")
    private Integer maxUsage; // null = unlimited (for MVP you can ignore)

    /* ---------- Status ---------- */

    @Column(nullable = false)
    private boolean revoked = false;

    /* ---------- Lifecycle ---------- */

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /* ---------- Domain Logic ---------- */

    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isUsageLimitReached() {
        return maxUsage != null && usageCount >= maxUsage;
    }

    public boolean isValid() {
        return !revoked && !isExpired() && !isUsageLimitReached();
    }

    public void markUsed() {
        this.used = true;
        this.usageCount++;
    }

    public void revoke() {
        this.revoked = true;
    }

    /* ---------- Convenience Getters ---------- */

    public DoctorProfile getDoctor() {
        return accessRequest != null ? accessRequest.getDoctor() : null;
    }

    public PatientProfile getPatient() {
        return accessRequest != null ? accessRequest.getPatient() : null;
    }

    public MedicalRecord getMedicalRecord() {
        return accessRequest != null ? accessRequest.getMedicalRecord() : null;
    }
}