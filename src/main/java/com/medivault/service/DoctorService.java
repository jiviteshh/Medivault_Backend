package com.medivault.service;

import com.medivault.dto.doctor.DoctorProfileRequest;
import com.medivault.dto.doctor.DoctorProfileResponse;
import com.medivault.exception.BadRequestException;
import com.medivault.exception.ResourceNotFoundException;
import com.medivault.model.DoctorProfile;
import com.medivault.model.User;
import com.medivault.model.enums.Role;
import com.medivault.model.enums.UserStatus;
import com.medivault.repository.DoctorProfileRepository;
import com.medivault.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DoctorService {

    private final DoctorProfileRepository doctorProfileRepository;
    private final UserRepository userRepository;

    /* ============================================================
       Create Doctor Profile
       ============================================================ */

    public DoctorProfileResponse createProfile(Long userId, DoctorProfileRequest request) {

        validateRequest(request);

        User user = getUser(userId);

        if (user.getRole() != Role.ROLE_DOCTOR) {
            throw new BadRequestException("User is not a doctor");
        }

        if (user.getStatus() != UserStatus.APPROVED) {
            throw new BadRequestException(
                    "Your account is " + user.getStatus().name().toLowerCase() +
                    ". Please wait for admin approval before accessing doctor features."
            );
        }

        if (doctorProfileRepository.existsByUserId(userId)) {
            throw new BadRequestException("Doctor profile already exists");
        }

        if (doctorProfileRepository.existsByLicenseNumber(request.getLicenseNumber())) {
            throw new BadRequestException("License number already registered");
        }

        DoctorProfile profile = DoctorProfile.builder()
                .user(user)
                .fullName(safe(request.getFullName()))
                .specialization(safe(request.getSpecialization()))
                .licenseNumber(safe(request.getLicenseNumber()))
                .hospitalName(safe(request.getHospitalName()))
                .phone(safe(request.getPhone()))
                .experienceYears(request.getExperienceYears())
                .bio(safe(request.getBio()))
                .previousHospitals(safe(request.getPreviousHospitals())) // ✅ NEW
                .verified(false)
                .build();

        DoctorProfile saved = doctorProfileRepository.save(profile);

        return mapToResponse(saved);
    }

    /* ============================================================
       Get Profile
       ============================================================ */

    @Transactional(readOnly = true)
    public DoctorProfileResponse getProfileByUserId(Long userId) {
        return mapToResponse(getEntityByUserId(userId));
    }

    /* ============================================================
       Internal Access
       ============================================================ */

    @Transactional(readOnly = true)
    public DoctorProfile getEntityByUserId(Long userId) {
        return doctorProfileRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Doctor profile not found")
                );
    }

    /* ============================================================
       Update Profile
       ============================================================ */

    public DoctorProfileResponse updateProfile(Long userId, DoctorProfileRequest request) {

        validateRequest(request);

        DoctorProfile profile = getEntityByUserId(userId);

        profile.setFullName(safe(request.getFullName()));
        profile.setSpecialization(safe(request.getSpecialization()));
        profile.setHospitalName(safe(request.getHospitalName()));
        profile.setPhone(safe(request.getPhone()));
        profile.setExperienceYears(request.getExperienceYears());
        profile.setBio(safe(request.getBio()));
        profile.setPreviousHospitals(safe(request.getPreviousHospitals())); // ✅ NEW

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

    private String safe(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private void validateRequest(DoctorProfileRequest request) {

        if (request == null) {
            throw new BadRequestException("Request cannot be null");
        }

        if (request.getFullName() == null || request.getFullName().isBlank()) {
            throw new BadRequestException("Full name is required");
        }

        if (request.getSpecialization() == null || request.getSpecialization().isBlank()) {
            throw new BadRequestException("Specialization is required");
        }

        if (request.getLicenseNumber() == null || request.getLicenseNumber().isBlank()) {
            throw new BadRequestException("License number is required");
        }

        if (request.getExperienceYears() != null && request.getExperienceYears() < 0) {
            throw new BadRequestException("Experience cannot be negative");
        }
    }

    private DoctorProfileResponse mapToResponse(DoctorProfile profile) {

        return new DoctorProfileResponse(
                profile.getId(),
                profile.getFullName(),
                profile.getSpecialization(),
                profile.getLicenseNumber(),
                profile.getHospitalName(),
                profile.getPhone(),
                profile.getExperienceYears(),
                profile.getBio(),
                profile.isVerified(),
                profile.getCreatedAt()
        );
    }
}