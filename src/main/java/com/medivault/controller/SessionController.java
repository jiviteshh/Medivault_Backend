package com.medivault.controller;

import com.medivault.dto.session.SessionResponse;
import com.medivault.model.AccessKey;
import com.medivault.security.UserPrincipal;
import com.medivault.service.AccessKeyService;
import com.medivault.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;
    private final AccessKeyService accessKeyService;

    /* ============================================================
       Patient → View Active Sessions
       GET /api/v1/sessions/active
       ============================================================ */

    @PreAuthorize("hasRole('PATIENT')")
    @GetMapping("/active")
    public ResponseEntity<List<SessionResponse>> getActiveSessions(
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        return ResponseEntity.ok(
                sessionService.getActiveSessionsForPatient(currentUser.getId())
        );
    }

    /* ============================================================
       Doctor → View My Active Sessions (patients I can currently access)
       GET /api/v1/sessions/doctor/active
       ============================================================ */

    @PreAuthorize("hasRole('DOCTOR')")
    @GetMapping("/doctor/active")
    public ResponseEntity<List<SessionResponse>> getDoctorActiveSessions(
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        return ResponseEntity.ok(
                sessionService.getActiveSessionsForDoctor(currentUser.getId())
        );
    }

    /* ============================================================
       Doctor → Start Session using Access Key
       POST /api/v1/sessions/start
       Body: { "accessKey": "..." }
       ============================================================ */

    @PreAuthorize("hasRole('DOCTOR')")
    @PostMapping("/start")
    public ResponseEntity<SessionResponse> startSession(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestBody Map<String, String> body
    ) {
        String providedKey = body.get("accessKey");
        AccessKey accessKey = accessKeyService.validateAccessKey(currentUser.getId(), providedKey);
        SessionResponse session = sessionService.startSession(accessKey, currentUser.getId());
        return ResponseEntity.ok(session);
    }

    /* ============================================================
       Doctor → Validate Session (safe: returns {valid:false} not 400)
       GET /api/v1/sessions/validate/{patientId}
       ============================================================ */

    @PreAuthorize("hasRole('DOCTOR')")
    @GetMapping("/validate/{patientId}")
    public ResponseEntity<Map<String, Object>> validateSession(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long patientId
    ) {
        try {
            sessionService.validateSession(currentUser.getId(), patientId);
            return ResponseEntity.ok(Map.of(
                    "valid", true,
                    "message", "Session is active"
            ));
        } catch (Exception e) {
            // No active session — return false instead of throwing so the
            // doctor search page can show "Request Access" rather than an error toast
            return ResponseEntity.ok(Map.of(
                    "valid", false,
                    "message", e.getMessage() != null ? e.getMessage() : "No active session"
            ));
        }
    }

    /* ============================================================
       Doctor OR Patient → End Session
       DELETE /api/v1/sessions/{sessionId}
       Doctor ends their own session; Patient revokes a doctor's access.
       ============================================================ */

    @PreAuthorize("hasAnyRole('DOCTOR', 'PATIENT')")
    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Map<String, Object>> endSession(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long sessionId
    ) {
        sessionService.endSessionByEitherParty(sessionId, currentUser.getId());
        return ResponseEntity.ok(Map.of(
                "message", "Session ended successfully",
                "success", true
        ));
    }
}