package com.medivault.service;

import com.medivault.dto.access.AccessKeyGenerateResponse;
import com.medivault.exception.BadRequestException;
import com.medivault.exception.ResourceNotFoundException;
import com.medivault.model.AccessKey;
import com.medivault.model.AccessRequest;
import com.medivault.repository.AccessKeyRepository;
import com.medivault.util.EncryptionUtil;
import com.medivault.util.KeyGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AccessKeyService {

    private final AccessKeyRepository accessKeyRepository;
    private final AccessRequestService accessRequestService;
    private final EncryptionUtil encryptionUtil;
    private final AuditLogService auditLogService;

    /* ============================================================
       Generate Access Key
       ============================================================ */

    public AccessKeyGenerateResponse generateAccessKey(
            Long doctorUserId,
            Long patientUserId,
            int validMinutes
    ) {

        if (validMinutes <= 0 || validMinutes > 120) {
            throw new BadRequestException("Invalid key duration");
        }

        AccessRequest request =
                accessRequestService.getApprovedRequest(doctorUserId, patientUserId);

        if (accessKeyRepository.existsByAccessRequest(request)) {
            throw new BadRequestException("Access key already generated");
        }

        String rawKey = KeyGeneratorUtil.generateAccessKey();
        String encryptedKey = encryptionUtil.encrypt(rawKey);

        AccessKey accessKey = AccessKey.builder()
                .accessRequest(request)
                .encryptedKey(encryptedKey)
                .expiresAt(LocalDateTime.now().plusMinutes(validMinutes))
                .revoked(false)
                .build();

        AccessKey saved = accessKeyRepository.save(accessKey);

        // 🔥 Audit
        auditLogService.log(
                request.getDoctor().getUser(),
                com.medivault.model.enums.AuditAction.GENERATE_ACCESS_KEY,
                "Generated access key",
                null
        );

        return new AccessKeyGenerateResponse(
                saved.getId(),
                rawKey,
                saved.getExpiresAt()
        );
    }

    /* ============================================================
       Validate Access Key
       ============================================================ */

    @Transactional(readOnly = true)
    public AccessKey validateAccessKey(
            Long doctorUserId,
            String providedKey
    ) {

        if (providedKey == null || providedKey.isBlank()) {
            throw new BadRequestException("Access key is required");
        }

        List<AccessKey> keys =
                accessKeyRepository.findAllByAccessRequest_Doctor_User_IdAndRevokedFalseAndExpiresAtAfter(
                        doctorUserId,
                        LocalDateTime.now()
                );

        for (AccessKey key : keys) {

            String decrypted = encryptionUtil.decrypt(key.getEncryptedKey());

            if (secureEquals(decrypted, providedKey)) {

                // 🔥 Audit
                auditLogService.log(
                        key.getDoctor().getUser(),
                        com.medivault.model.enums.AuditAction.START_SESSION,
                        "Access key validated",
                        null
                );

                return key;
            }
        }

        throw new BadRequestException("Invalid or expired access key");
    }

    /* ============================================================
       Revoke Access Key
       ============================================================ */

    public void revokeKey(Long patientUserId, Long accessKeyId) {

        AccessKey accessKey = accessKeyRepository.findById(accessKeyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Access key not found")
                );

        if (!accessKey.getPatient()
                .getUser()
                .getId()
                .equals(patientUserId)) {

            throw new BadRequestException("Unauthorized key revocation");
        }

        if (accessKey.isRevoked()) {
            return; // already revoked
        }

        accessKey.setRevoked(true);

        // 🔥 Audit
        auditLogService.log(
                accessKey.getPatient().getUser(),
                com.medivault.model.enums.AuditAction.REVOKE_ACCESS,
                "Access key revoked",
                null
        );
    }

    /* ============================================================
       Constant-time comparison
       ============================================================ */

    private boolean secureEquals(String a, String b) {

        if (a == null || b == null) return false;
        if (a.length() != b.length()) return false;

        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}