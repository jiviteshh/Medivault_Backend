package com.medivault.service;

import com.medivault.dto.access.AccessApprovalRequest;
import com.medivault.dto.access.AccessRequestDto;
import com.medivault.exception.BadRequestException;
import com.medivault.exception.ResourceNotFoundException;
import com.medivault.model.*;
import com.medivault.model.enums.AccessStatus;
import com.medivault.repository.AccessKeyRepository;
import com.medivault.repository.AccessRequestRepository;
import com.medivault.repository.ActiveSessionRepository;
import com.medivault.repository.DoctorProfileRepository;
import com.medivault.util.EncryptionUtil;
import com.medivault.util.KeyGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AccessRequestService {

    private final AccessRequestRepository accessRequestRepository;
    private final AccessKeyRepository accessKeyRepository;
    private final ActiveSessionRepository activeSessionRepository;
    private final PatientService patientService;
    private final DoctorProfileRepository doctorProfileRepository;
    private final AuditLogService auditLogService;
    private final EncryptionUtil encryptionUtil;

    /* ============================================================
       Doctor → Create Access Request
       ============================================================ */

    public AccessRequestDto createAccessRequest(
            Long doctorUserId,
            Long patientUserId) {

        if (doctorUserId.equals(patientUserId)) {
            throw new BadRequestException("Doctor cannot request access to self");
        }

        DoctorProfile doctor = doctorProfileRepository.findByUserId(doctorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));

        PatientProfile patient = patientService.getEntityByUserId(patientUserId);

        boolean alreadyPending = accessRequestRepository.existsByDoctorAndPatientAndStatus(
                doctor,
                patient,
                AccessStatus.PENDING);

        if (alreadyPending) {
            throw new BadRequestException("Access request already pending");
        }

        AccessRequest request = AccessRequest.builder()
                .doctor(doctor)
                .patient(patient)
                .reason("Access requested")
                .status(AccessStatus.PENDING)
                .build();

        AccessRequest saved = accessRequestRepository.save(request);

        // 🔥 Audit
        auditLogService.logAccessRequest(doctor.getUser(), null);

        return mapToDto(saved);
    }

    /* ============================================================
       Patient → View All Requests
       ============================================================ */

    @Transactional(readOnly = true)
    public List<AccessRequestDto> getRequestsForPatient(Long patientUserId) {

        PatientProfile patient = patientService.getEntityByUserId(patientUserId);

        return accessRequestRepository.findAllByPatient(patient)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /* ============================================================
       Patient → Approve with Duration Control
       ============================================================ */

    public AccessRequestDto approveAccessRequest(
            Long patientUserId,
            Long requestId,
            AccessApprovalRequest approvalRequest) {

        PatientProfile patient = patientService.getEntityByUserId(patientUserId);

        AccessRequest request = accessRequestRepository
                .findByIdAndPatient(requestId, patient)
                .orElseThrow(() -> new ResourceNotFoundException("Access request not found"));

        if (!request.isPending()) {
            throw new BadRequestException("Request already processed");
        }

        // ⏰ Calculate expiration based on patient input
        LocalDateTime expiresAt;
        int durationHours;

        if (approvalRequest.getDurationHours() != null) {
            // Option 1: Duration in hours
            durationHours = approvalRequest.getDurationHours();
            expiresAt = LocalDateTime.now().plusHours(durationHours);
        }
        else if (approvalRequest.getAccessDuration() != null) {
            // Option 2: Predefined duration
            durationHours = switch(approvalRequest.getAccessDuration()) {
                case "6_HOURS" -> 6;
                case "12_HOURS" -> 12;
                case "24_HOURS" -> 24;
                case "48_HOURS" -> 48;
                default -> 24;
            };
            expiresAt = LocalDateTime.now().plusHours(durationHours);
        }
        else if (approvalRequest.getExpiresAt() != null) {
            // Option 3: Custom expiration time
            expiresAt = approvalRequest.getExpiresAt();

            // Validate: expiration in future
            if (expiresAt.isBefore(LocalDateTime.now())) {
                throw new BadRequestException("Expiration time must be in future");
            }

            // Maximum limit: no more than 30 days
            LocalDateTime maxExpiry = LocalDateTime.now().plusDays(30);
            if (expiresAt.isAfter(maxExpiry)) {
                throw new BadRequestException("Access cannot exceed 30 days");
            }

            // Calculate duration
            durationHours = (int)Math.ceil(
                ChronoUnit.HOURS.between(LocalDateTime.now(), expiresAt)
            );
        }
        else {
            // Default: 24 hours
            durationHours = 24;
            expiresAt = LocalDateTime.now().plusHours(24);
        }

        // Update access request
        request.setStatus(AccessStatus.APPROVED);
        request.setApprovedAt(LocalDateTime.now());
        request.setAccessDurationHours(durationHours);
        request.setExpiresAt(expiresAt);
        request.setRespondedAt(LocalDateTime.now());

        accessRequestRepository.save(request);

        // ✅ Create access key with patient-selected expiration
        String rawKey = KeyGeneratorUtil.generateAccessKey();
        String encryptedKey = encryptionUtil.encrypt(rawKey);

        AccessKey accessKey = AccessKey.builder()
                .accessRequest(request)
                .encryptedKey(encryptedKey)
                .expiresAt(expiresAt)
                .revoked(false)
                .build();

        AccessKey savedKey = accessKeyRepository.save(accessKey);

        // ✅ Auto-create ActiveSession immediately so doctor can access records
        //    without a separate /sessions/start call (frontend has no UI for that).
        //    Expire any existing active session for this doctor-patient pair first.
        activeSessionRepository
                .findByDoctor_IdAndPatient_IdAndActiveTrueAndExpiresAtAfter(
                        request.getDoctor().getId(),
                        patient.getId(),
                        LocalDateTime.now()
                )
                .ifPresent(old -> old.endSession());

        ActiveSession session = ActiveSession.builder()
                .doctor(request.getDoctor())
                .patient(patient)
                .accessKey(savedKey)
                .expiresAt(expiresAt)
                .active(true)
                .build();

        activeSessionRepository.save(session);

        // 🔥 Audit
        auditLogService.logAccessApproved(patient.getUser(), null);

        return mapToDto(request);
    }

    /* ============================================================
       Patient → Approve / Reject
       ============================================================ */

    public AccessRequestDto updateRequestStatus(
            Long patientUserId,
            Long requestId,
            AccessStatus newStatus) {

        if (newStatus == AccessStatus.PENDING) {
            throw new BadRequestException("Invalid status transition");
        }

        PatientProfile patient = patientService.getEntityByUserId(patientUserId);

        AccessRequest request = accessRequestRepository
                .findByIdAndPatient(requestId, patient)
                .orElseThrow(() -> new ResourceNotFoundException("Access request not found"));

        if (!request.isPending()) {
            throw new BadRequestException("Request already processed");
        }

        if (newStatus == AccessStatus.APPROVED) {
            request.approve();

            // 🔥 Audit
            auditLogService.logAccessApproved(patient.getUser(), null);

        } else if (newStatus == AccessStatus.REJECTED) {
            request.reject();

            // 🔥 Audit
            auditLogService.logAccessRejected(patient.getUser(), null);

        } else {
            throw new BadRequestException("Unsupported status change");
        }

        return mapToDto(request);
    }

    /* ============================================================
       Internal Check (Used by other services)
       ============================================================ */

    @Transactional(readOnly = true)
    public AccessRequest getApprovedRequest(
            Long doctorUserId,
            Long patientUserId) {

        DoctorProfile doctor = doctorProfileRepository.findByUserId(doctorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));

        PatientProfile patient = patientService.getEntityByUserId(patientUserId);

        List<AccessRequest> requests = accessRequestRepository
                .findByDoctorAndPatientAndStatus(
                        doctor,
                        patient,
                        AccessStatus.APPROVED);

        if (requests.isEmpty()) {
            throw new BadRequestException("No approved access request found");
        }

        return requests.get(0); // MVP: return first approved
    }

    /* ============================================================
       Mapper
       ============================================================ */

    private AccessRequestDto mapToDto(AccessRequest request) {

        return new AccessRequestDto(
                request.getId(),
                request.getDoctor().getId(),
                request.getDoctor().getFullName(),
                request.getPatient().getId(),
                request.getMedicalRecord() != null
                        ? request.getMedicalRecord().getId()
                        : null,
                request.getReason(),
                request.getStatus(),
                request.getRequestedAt(),
                request.getRespondedAt(),
                request.getAccessDurationHours(),
                request.getExpiresAt()
        );
    }
}