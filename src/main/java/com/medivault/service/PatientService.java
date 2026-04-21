package com.medivault.service;

import com.medivault.dto.patient.PatientProfileRequest;
import com.medivault.dto.patient.PatientProfileResponse;
import com.medivault.exception.BadRequestException;
import com.medivault.exception.ResourceNotFoundException;
import com.medivault.model.PatientProfile;
import com.medivault.model.User;
import com.medivault.model.enums.Role;
import com.medivault.repository.PatientProfileRepository;
import com.medivault.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PatientService {

    private final PatientProfileRepository patientProfileRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    /* ============================================================
       Create Profile
       ============================================================ */

    public PatientProfileResponse createProfile(Long userId, PatientProfileRequest request) {

        validateRequest(request);

        User user = getUser(userId);

        if (user.getRole() != Role.ROLE_PATIENT) {
            throw new BadRequestException("User is not a patient");
        }

        if (patientProfileRepository.existsByUserId(userId)) {
            throw new BadRequestException("Patient profile already exists");
        }

        PatientProfile profile = PatientProfile.builder()
                .user(user)
                .fullName(sanitize(request.getFullName()))
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .phone(sanitize(request.getPhone()))
                .address(sanitize(request.getAddress()))
                .bloodGroup(request.getBloodGroup())
                .build();

        PatientProfile saved = patientProfileRepository.save(profile);

        auditLogService.logUpdateProfile(user);

        return mapToResponse(saved);
    }

    /* ============================================================
       Get Profile
       ============================================================ */

    @Transactional(readOnly = true)
    public PatientProfileResponse getProfileByUserId(Long userId) {
        PatientProfile profile = getEntityByUserId(userId);
        return mapToResponse(profile);
    }

    /* ============================================================
       Internal Entity Access
       ============================================================ */

    @Transactional(readOnly = true)
    public PatientProfile getEntityByUserId(Long userId) {
        return patientProfileRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Patient profile not found")
                );
    }

    /* ============================================================
       Update Profile
       ============================================================ */

    public PatientProfileResponse updateProfile(Long userId, PatientProfileRequest request) {

        validateRequest(request);

        PatientProfile profile = getEntityByUserId(userId);

        if (request.getFullName() != null) {
            profile.setFullName(sanitize(request.getFullName()));
        }

        if (request.getDateOfBirth() != null) {
            profile.setDateOfBirth(request.getDateOfBirth());
        }

        if (request.getGender() != null) {
            profile.setGender(request.getGender());
        }

        if (request.getPhone() != null) {
            profile.setPhone(sanitize(request.getPhone()));
        }

        if (request.getAddress() != null) {
            profile.setAddress(sanitize(request.getAddress()));
        }

        if (request.getBloodGroup() != null) {
            profile.setBloodGroup(request.getBloodGroup());
        }

        auditLogService.logUpdateProfile(profile.getUser());

        return mapToResponse(profile);
    }

    /* ============================================================
       Helpers
       ============================================================ */

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );
    }

    private void validateRequest(PatientProfileRequest request) {

        if (request == null) {
            throw new BadRequestException("Request cannot be null");
        }

        if (request.getFullName() == null || request.getFullName().isBlank()) {
            throw new BadRequestException("Full name is required");
        }
    }

    private String sanitize(String input) {
        return input != null ? input.trim() : null;
    }

    private PatientProfileResponse mapToResponse(PatientProfile profile) {

        return new PatientProfileResponse(
                profile.getId(),
                profile.getFullName(),
                profile.getDateOfBirth(),
                profile.getGender(),
                profile.getPhone(),
                profile.getAddress(),
                profile.getBloodGroup(),
                profile.getCreatedAt()
        );
    }
}