package com.medivault.service;

import com.medivault.dto.admin.PendingDoctorResponse;
import com.medivault.exception.BadRequestException;
import com.medivault.exception.ResourceNotFoundException;
import com.medivault.model.User;
import com.medivault.model.enums.Role;
import com.medivault.model.enums.UserStatus;
import com.medivault.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminService {

    private final UserRepository userRepository;

    /* ============================================================
       List All Pending Doctors
       ============================================================ */

    @Transactional(readOnly = true)
    public List<PendingDoctorResponse> getPendingDoctors() {
        return userRepository
                .findAllByRoleAndStatus(Role.ROLE_DOCTOR, UserStatus.PENDING)
                .stream()
                .map(PendingDoctorResponse::new)
                .collect(Collectors.toList());
    }

    /* ============================================================
       Approve Doctor
       ============================================================ */

    public PendingDoctorResponse approveDoctor(Long userId) {
        User user = getDoctorUser(userId);

        if (user.getStatus() == UserStatus.APPROVED) {
            throw new BadRequestException("Doctor is already approved");
        }

        user.setStatus(UserStatus.APPROVED);
        return new PendingDoctorResponse(user);
    }

    /* ============================================================
       Reject Doctor
       ============================================================ */

    public PendingDoctorResponse rejectDoctor(Long userId) {
        User user = getDoctorUser(userId);

        if (user.getStatus() == UserStatus.REJECTED) {
            throw new BadRequestException("Doctor is already rejected");
        }

        user.setStatus(UserStatus.REJECTED);
        return new PendingDoctorResponse(user);
    }

    /* ============================================================
       Helper
       ============================================================ */

    private User getDoctorUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (user.getRole() != Role.ROLE_DOCTOR) {
            throw new BadRequestException("User is not a doctor");
        }

        return user;
    }
}
