package com.medivault.service;

import com.medivault.dto.session.SessionResponse;
import com.medivault.exception.BadRequestException;
import com.medivault.exception.ResourceNotFoundException;
import com.medivault.model.*;
import com.medivault.repository.ActiveSessionRepository;
import com.medivault.repository.DoctorProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SessionService {

    private final ActiveSessionRepository activeSessionRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final AuditLogService auditLogService;

    /* ============================================================
       Start Session
       ============================================================ */

    public SessionResponse startSession(
            AccessKey accessKey,
            Long doctorUserId
    ) {

        if (accessKey == null || !accessKey.isValid()) {
            throw new BadRequestException("Invalid or expired access key");
        }

        DoctorProfile doctor = doctorProfileRepository.findByUserId(doctorUserId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Doctor profile not found")
                );

        if (!accessKey.getDoctor().getId().equals(doctor.getId())) {
            throw new BadRequestException("Access key does not belong to this doctor");
        }

        // Prevent duplicate session (same key)
        if (activeSessionRepository.existsByAccessKeyAndActiveTrue(accessKey)) {
            throw new BadRequestException("Session already active");
        }

        // ✅ FIXED METHOD
        if (activeSessionRepository.existsByDoctor_IdAndPatient_IdAndActiveTrue(
                doctor.getId(),
                accessKey.getPatient().getId()
        )) {
            throw new BadRequestException("Session already active for this patient");
        }

        ActiveSession session = ActiveSession.builder()
                .doctor(doctor)
                .patient(accessKey.getPatient())
                .accessKey(accessKey)
                .expiresAt(accessKey.getExpiresAt())
                .active(true)
                .build();

        accessKey.setRevoked(true);

        ActiveSession saved = activeSessionRepository.save(session);

        auditLogService.logSessionStart(doctor.getUser(), null);

        return mapToResponse(saved);
    }

    /* ============================================================
       Validate Session
       ============================================================ */

    @Transactional(readOnly = true)
    public void validateSession(
            Long doctorUserId,
            Long patientId
    ) {

        DoctorProfile doctor = doctorProfileRepository.findByUserId(doctorUserId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Doctor profile not found")
                );

        activeSessionRepository
                .findByDoctor_IdAndPatient_IdAndActiveTrueAndExpiresAtAfter(
                        doctor.getId(),
                        patientId,
                        LocalDateTime.now()
                )
                .orElseThrow(() ->
                        new BadRequestException("No active session found")
                );
    }

    /* ============================================================
       End Session
       ============================================================ */

    public void endSession(Long sessionId, Long doctorUserId) {

        ActiveSession session = activeSessionRepository.findById(sessionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Session not found")
                );

        if (!session.getDoctor().getUser().getId().equals(doctorUserId)) {
            throw new BadRequestException("Unauthorized session termination");
        }

        if (!session.isActive()) return;

        session.endSession();

        auditLogService.logSessionEnd(
                session.getDoctor().getUser(),
                null
        );
    }

    /**
     * Ends a session when called by either the doctor (ending their own session)
     * or the patient (revoking a doctor's access). Validates that the caller
     * is either the session's doctor or the session's patient.
     */
    public void endSessionByEitherParty(Long sessionId, Long callerUserId) {

        ActiveSession session = activeSessionRepository.findById(sessionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Session not found")
                );

        boolean isDoctor  = session.getDoctor().getUser().getId().equals(callerUserId);
        boolean isPatient = session.getPatient().getUser().getId().equals(callerUserId);

        if (!isDoctor && !isPatient) {
            throw new BadRequestException("Unauthorized: you are not part of this session");
        }

        if (!session.isActive()) return;

        session.endSession();

        auditLogService.logSessionEnd(
                session.getDoctor().getUser(),
                null
        );
    }

    /* ============================================================
       Patient → Active Sessions
       ============================================================ */

    @Transactional(readOnly = true)
    public List<SessionResponse> getActiveSessionsForPatient(Long patientUserId) {

        return activeSessionRepository
                .findAllByPatient_User_IdAndActiveTrue(patientUserId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /* ============================================================
       Doctor → Active Sessions
       ============================================================ */

    @Transactional(readOnly = true)
    public List<SessionResponse> getActiveSessionsForDoctor(Long doctorUserId) {

        return activeSessionRepository
                .findAllByDoctor_User_IdAndActiveTrue(doctorUserId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /* ============================================================
       Auto Expire
       ============================================================ */

    public void expireSessions() {

        List<ActiveSession> expired =
                activeSessionRepository
                        .findAllByActiveTrueAndExpiresAtBefore(LocalDateTime.now());

        for (ActiveSession session : expired) {

            if (!session.isActive()) continue;

            session.endSession();

            auditLogService.logSessionEnd(
                    session.getDoctor().getUser(),
                    null
            );
        }
    }

    /* ============================================================
       Mapper
       ============================================================ */

    private SessionResponse mapToResponse(ActiveSession session) {

        return new SessionResponse(
                session.getId(),
                session.getDoctor().getUser().getId(),   // doctor USER id (not profile id)
                session.getDoctor().getFullName(),
                session.getPatient().getUser().getId(),  // patient USER id (not profile id)
                session.getPatient().getFullName(),
                session.getStartedAt(),
                session.getExpiresAt(),
                session.isActive()
        );
    }
}