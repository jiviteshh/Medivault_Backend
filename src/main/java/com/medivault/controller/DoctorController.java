package com.medivault.controller;

import com.medivault.dto.doctor.DoctorProfileRequest;
import com.medivault.dto.doctor.DoctorProfileResponse;
import com.medivault.security.UserPrincipal;
import com.medivault.service.DoctorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/doctor")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCTOR')")
public class DoctorController {

    private final DoctorService doctorService;

    /* ============================================================
       Create Profile
       ============================================================ */

    @PostMapping("/profile")
    public ResponseEntity<Map<String, Object>> createProfile(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody DoctorProfileRequest request
    ) {

        DoctorProfileResponse response =
                doctorService.createProfile(currentUser.getId(), request);

        return ResponseEntity.ok(Map.of(
                "message", "Doctor profile created",
                "data", response
        ));
    }

    /* ============================================================
       Get Own Profile
       ============================================================ */

    @GetMapping("/profile")
    public ResponseEntity<DoctorProfileResponse> getProfile(
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        return ResponseEntity.ok(
                doctorService.getProfileByUserId(currentUser.getId())
        );
    }

    /* ============================================================
       Update Profile
       ============================================================ */

    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody DoctorProfileRequest request
    ) {

        DoctorProfileResponse response =
                doctorService.updateProfile(currentUser.getId(), request);

        return ResponseEntity.ok(Map.of(
                "message", "Profile updated successfully",
                "data", response
        ));
    }

    /* ============================================================
       PUBLIC VIEW (Future UI / Patient view doctor)
       ============================================================ */

    @PreAuthorize("hasAnyRole('PATIENT','DOCTOR')")
    @GetMapping("/public/{doctorId}")
    public ResponseEntity<DoctorProfileResponse> getDoctorPublicProfile(
            @PathVariable Long doctorId
    ) {
        return ResponseEntity.ok(
                doctorService.getProfileByUserId(doctorId)
        );
    }
}