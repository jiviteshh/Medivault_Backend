package com.medivault.controller;

import com.medivault.dto.admin.PendingDoctorResponse;
import com.medivault.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    /* ============================================================
       GET /api/v1/admin/doctors/pending
       Lists all doctors whose status is PENDING
       ============================================================ */

    @GetMapping("/doctors/pending")
    public ResponseEntity<List<PendingDoctorResponse>> getPendingDoctors() {
        return ResponseEntity.ok(adminService.getPendingDoctors());
    }

    /* ============================================================
       PUT /api/v1/admin/doctors/{id}/approve
       Approves a pending doctor account
       ============================================================ */

    @PutMapping("/doctors/{id}/approve")
    public ResponseEntity<Map<String, Object>> approveDoctor(@PathVariable Long id) {
        PendingDoctorResponse response = adminService.approveDoctor(id);
        return ResponseEntity.ok(Map.of(
                "message", "Doctor approved successfully",
                "data",    response
        ));
    }

    /* ============================================================
       PUT /api/v1/admin/doctors/{id}/reject
       Rejects a pending doctor account
       ============================================================ */

    @PutMapping("/doctors/{id}/reject")
    public ResponseEntity<Map<String, Object>> rejectDoctor(@PathVariable Long id) {
        PendingDoctorResponse response = adminService.rejectDoctor(id);
        return ResponseEntity.ok(Map.of(
                "message", "Doctor rejected",
                "data",    response
        ));
    }
}
