package com.medivault.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medivault.dto.medical.RecordResponse;
import com.medivault.dto.medical.RecordUploadRequest;
import com.medivault.exception.BadRequestException;
import com.medivault.security.UserPrincipal;
import com.medivault.service.MedicalRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;
    private final ObjectMapper objectMapper;

    /* ============================================================
       PATIENT ENDPOINTS
       ============================================================ */

    @PreAuthorize("hasRole('PATIENT')")
    @PostMapping(
            value = "/patient/records",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public RecordResponse uploadRecord(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestPart("file") List<MultipartFile> files,   // ✅ FIXED
            @RequestPart("metadata") String metadataJson
    ) {

        RecordUploadRequest request;

        try {
            request = objectMapper.readValue(metadataJson, RecordUploadRequest.class);
        } catch (Exception e) {
            throw new BadRequestException("Invalid metadata format");
        }

        return medicalRecordService.uploadRecord(
                currentUser.getId(),
                files,
                request
        );
    }

    @PreAuthorize("hasRole('PATIENT')")
    @GetMapping("/patient/records")
    public List<RecordResponse> getPatientRecords(
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        return medicalRecordService.getRecordsForPatient(currentUser.getId());
    }

    @PreAuthorize("hasRole('PATIENT')")
    @GetMapping("/patient/records/latest")
    public RecordResponse getLatestRecord(
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        return medicalRecordService.getLatestRecord(currentUser.getId());
    }

    @PreAuthorize("hasRole('PATIENT')")
    @GetMapping("/patient/records/history")
    public List<RecordResponse> getHistory(
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        return medicalRecordService.getRecordHistory(currentUser.getId());
    }

    @PreAuthorize("hasRole('PATIENT')")
    @DeleteMapping("/patient/records/{recordId}")
    public void deleteRecord(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long recordId
    ) {
        medicalRecordService.deleteRecord(currentUser.getId(), recordId);
    }

    /* ============================================================
       DOCTOR ENDPOINTS
       ============================================================ */

    @PreAuthorize("hasRole('DOCTOR')")
    @GetMapping("/doctor/records/{patientId}")
    public List<RecordResponse> getRecordsForDoctor(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long patientId
    ) {
        return medicalRecordService.getRecordsForDoctor(
                currentUser.getId(),
                patientId
        );
    }

    @PreAuthorize("hasRole('DOCTOR')")
    @GetMapping("/doctor/records/view/{recordId}")
    public RecordResponse getSingleRecord(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long recordId
    ) {
        return medicalRecordService.getSingleRecordForDoctor(
                currentUser.getId(),
                recordId
        );
    }

    /* ============================================================
       SHARED
       ============================================================ */

    @PreAuthorize("hasAnyRole('PATIENT','DOCTOR')")
    @GetMapping("/records/{recordId}/download")
    public String getDownloadUrl(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long recordId
    ) {
        return medicalRecordService.generateDownloadUrl(
                currentUser.getId(),
                recordId
        );
    }
}