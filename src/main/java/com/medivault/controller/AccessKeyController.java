package com.medivault.controller;

import com.medivault.dto.access.AccessKeyGenerateResponse;
import com.medivault.security.UserPrincipal;
import com.medivault.service.AccessKeyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/access-keys")
@RequiredArgsConstructor
public class AccessKeyController {

    private final AccessKeyService accessKeyService;

    /* ============================================================
       Doctor → Generate a time-bound access key
       POST /api/v1/access-keys/generate?patientUserId=X&validMinutes=Y
       ============================================================ */

    @PreAuthorize("hasRole('DOCTOR')")
    @PostMapping("/generate")
    public ResponseEntity<AccessKeyGenerateResponse> generateAccessKey(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam Long patientUserId,
            @RequestParam(defaultValue = "60") Integer validMinutes
    ) {
        AccessKeyGenerateResponse response = accessKeyService.generateAccessKey(
                currentUser.getId(),
                patientUserId,
                validMinutes
        );
        return ResponseEntity.ok(response);
    }

    /* ============================================================
       Patient → Revoke an access key
       DELETE /api/v1/access-keys/{keyId}/revoke
       ============================================================ */

    @PreAuthorize("hasRole('PATIENT')")
    @DeleteMapping("/{keyId}/revoke")
    public ResponseEntity<Map<String, Object>> revokeAccessKey(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long keyId
    ) {
        accessKeyService.revokeKey(currentUser.getId(), keyId);
        return ResponseEntity.ok(Map.of(
                "message", "Access key revoked successfully",
                "success", true
        ));
    }
}
