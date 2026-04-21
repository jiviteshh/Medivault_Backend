package com.medivault.controller;

import com.medivault.dto.patient.PatientProfileRequest;
import com.medivault.dto.patient.PatientProfileResponse;
import com.medivault.security.UserPrincipal;
import com.medivault.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/patient")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATIENT')")
public class PatientController {

    private final PatientService patientService;

    /* ============================================================
       Create Profile
       ============================================================ */

    @PostMapping("/profile")
    public ResponseEntity<Map<String, Object>> createProfile(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody PatientProfileRequest request
    ) {

        PatientProfileResponse response =
                patientService.createProfile(currentUser.getId(), request);

        return ResponseEntity.ok(Map.of(
                "message", "Patient profile created",
                "data", response
        ));
    }

    /* ============================================================
       Get Own Profile
       ============================================================ */

    @GetMapping("/profile")
    public ResponseEntity<PatientProfileResponse> getProfile(
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        return ResponseEntity.ok(
                patientService.getProfileByUserId(currentUser.getId())
        );
    }

    /* ============================================================
       Update Profile
       ============================================================ */

    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody PatientProfileRequest request
    ) {

        PatientProfileResponse response =
                patientService.updateProfile(currentUser.getId(), request);

        return ResponseEntity.ok(Map.of(
                "message", "Profile updated successfully",
                "data", response
        ));
    }

    /* ============================================================
       OPTIONAL (Future use: limited public view)
       ============================================================ */

    @PreAuthorize("hasRole('DOCTOR')")
    @GetMapping("/public/{patientId}")
    public ResponseEntity<PatientProfileResponse> getPatientForDoctor(
            @PathVariable Long patientId
    ) {
        return ResponseEntity.ok(
                patientService.getProfileByUserId(patientId)
        );
    }
}