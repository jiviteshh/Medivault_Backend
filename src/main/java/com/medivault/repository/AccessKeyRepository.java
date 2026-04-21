package com.medivault.repository;

import com.medivault.model.AccessKey;
import com.medivault.model.AccessRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AccessKeyRepository extends JpaRepository<AccessKey, Long> {

    /* ---------- Relation ---------- */

    Optional<AccessKey> findByAccessRequest(AccessRequest accessRequest);

    boolean existsByAccessRequest(AccessRequest accessRequest);

    /* ---------- Validation ---------- */

    Optional<AccessKey> findByEncryptedKeyAndRevokedFalseAndExpiresAtAfter(
            String encryptedKey,
            LocalDateTime now
    );

    boolean existsByEncryptedKey(String encryptedKey);

    List<AccessKey> findAllByRevokedFalseAndExpiresAtAfter(LocalDateTime now);

    /* ---------- 🔥 IMPORTANT (NEW) ---------- */

    List<AccessKey> findAllByAccessRequest_Doctor_User_IdAndRevokedFalseAndExpiresAtAfter(
            Long doctorUserId,
            LocalDateTime now
    );

    /* ---------- Cleanup ---------- */

    void deleteByExpiresAtBefore(LocalDateTime time);
}