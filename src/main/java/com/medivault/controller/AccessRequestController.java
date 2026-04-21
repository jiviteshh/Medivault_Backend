package com.medivault.controller;

import com.medivault.dto.access.AccessApprovalRequest;
import com.medivault.dto.access.AccessRequestDto;
import com.medivault.model.enums.AccessStatus;
import com.medivault.security.UserPrincipal;
import com.medivault.service.AccessRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/access-requests")
@RequiredArgsConstructor
public class AccessRequestController {

    private final AccessRequestService accessRequestService;

    /* ============================================================
       Doctor → Create Access Request
       ============================================================ */

    @PreAuthorize("hasRole('DOCTOR')")
    @PostMapping("/doctor/{patientId}")
    public ResponseEntity<AccessRequestDto> requestAccess(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long patientId
    ) {

        AccessRequestDto response =
                accessRequestService.createAccessRequest(
                        currentUser.getId(),
                        patientId   // ✅ FIXED (removed extra param)
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /* ============================================================
       Patient → View All Requests
       ============================================================ */

    @PreAuthorize("hasRole('PATIENT')")
    @GetMapping("/patient")
    public ResponseEntity<List<AccessRequestDto>> getPatientRequests(
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {

        return ResponseEntity.ok(
                accessRequestService.getRequestsForPatient(
                        currentUser.getId()
                )
        );
    }

    /* ============================================================
       Patient → Approve Access Request with Duration Control
       ============================================================ */

    @PreAuthorize("hasRole('PATIENT')")
    @PostMapping("/patient/{requestId}/approve")
    public ResponseEntity<Map<String, Object>> approveAccessRequest(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long requestId,
            @Valid @RequestBody AccessApprovalRequest approvalRequest
    ) {

        AccessRequestDto response = accessRequestService.approveAccessRequest(
                currentUser.getId(),
                requestId,
                approvalRequest
        );

        return ResponseEntity.ok(Map.of(
                "message", "Access approved",
                "accessDurationHours", response.getAccessDurationHours(),
                "expiresAt", response.getExpiresAt(),
                "data", response
        ));
    }

    /* ============================================================
       Patient → Approve with Duration (Frontend primary endpoint)
       PUT /api/v1/access-requests/patient/{requestId}/approve-with-duration?validMinutes=30
       ============================================================ */

    @PreAuthorize("hasRole('PATIENT')")
    @PutMapping("/patient/{requestId}/approve-with-duration")
    public ResponseEntity<Map<String, Object>> approveWithDuration(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long requestId,
            @RequestParam(defaultValue = "60") int validMinutes
    ) {
        // Convert minutes → hours (round up; minimum 1 hour)
        int durationHours = Math.max(1, (int) Math.ceil(validMinutes / 60.0));

        AccessApprovalRequest approvalRequest = new AccessApprovalRequest();
        approvalRequest.setDurationHours(durationHours);

        AccessRequestDto response = accessRequestService.approveAccessRequest(
                currentUser.getId(),
                requestId,
                approvalRequest
        );

        return ResponseEntity.ok(Map.of(
                "message", "Access approved",
                "validMinutes", validMinutes,
                "accessDurationHours", response.getAccessDurationHours(),
                "expiresAt", response.getExpiresAt(),
                "data", response
        ));
    }

    /* ============================================================
       Patient → Reject Access Request
       ============================================================ */

    @PreAuthorize("hasRole('PATIENT')")
    @PostMapping("/patient/{requestId}/reject")
    public ResponseEntity<Map<String, Object>> rejectAccessRequest(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long requestId
    ) {

        accessRequestService.updateRequestStatus(
                currentUser.getId(),
                requestId,
                AccessStatus.REJECTED
        );

        return ResponseEntity.ok(Map.of(
                "message", "Access request rejected"
        ));
    }

    /* ============================================================
       Patient → Approve / Reject Access Request (Legacy)
       ============================================================ */

    @PreAuthorize("hasRole('PATIENT')")
    @PutMapping("/patient/{requestId}")
    public ResponseEntity<AccessRequestDto> updateRequestStatus(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long requestId,
            @RequestParam AccessStatus status
    ) {

        AccessRequestDto response =
                accessRequestService.updateRequestStatus(
                        currentUser.getId(),
                        requestId,
                        status
                );

        return ResponseEntity.ok(response);
    }
}