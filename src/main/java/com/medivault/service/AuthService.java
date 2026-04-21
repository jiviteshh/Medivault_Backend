package com.medivault.service;

import com.medivault.dto.auth.JwtResponse;
import com.medivault.dto.auth.LoginRequest;
import com.medivault.dto.auth.RegisterRequest;
import com.medivault.exception.BadRequestException;
import com.medivault.model.User;
import com.medivault.model.enums.Role;
import com.medivault.model.enums.UserStatus;
import com.medivault.repository.UserRepository;
import com.medivault.security.UserPrincipal;
import com.medivault.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    /* ============================================================
       REGISTER
       ============================================================ */

    public void register(RegisterRequest request) {

        validateRegisterRequest(request);

        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email already in use");
        }

        Role role = parseRoleSafely(request.getRole());

        if (role == Role.ROLE_ADMIN) {
            throw new BadRequestException("Admin registration not allowed");
        }

        // ICMR ID required for doctors
        if (role == Role.ROLE_DOCTOR) {
            if (request.getIcmrId() == null || request.getIcmrId().isBlank()) {
                throw new BadRequestException("ICMR ID is required for doctor registration");
            }
        }

        validatePasswordStrength(request.getPassword());

        // Doctors start as PENDING; patients are immediately APPROVED
        UserStatus status = (role == Role.ROLE_DOCTOR)
                ? UserStatus.PENDING
                : UserStatus.APPROVED;

        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .status(status)
                .enabled(true)
                .icmrId(role == Role.ROLE_DOCTOR ? request.getIcmrId().trim().toUpperCase() : null)
                .build();

        User savedUser = userRepository.save(user);

        auditLogService.logRegister(savedUser);
    }

    /* ============================================================
       LOGIN
       ============================================================ */

    public JwtResponse login(LoginRequest request) {

        validateLoginRequest(request);

        String email = normalizeEmail(request.getEmail());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.getPassword()
                )
        );

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        if (!user.isEnabled()) {
            throw new BadRequestException("Account disabled");
        }

        String token = jwtTokenProvider.generateToken(authentication);

        auditLogService.logLogin(user);

        // ✅ Include status so frontend can gate the UI
        return new JwtResponse(
                token,
                user.getId(),
                user.getRole().name(),
                user.getStatus().name()
        );
    }

    /* ============================================================
       Helpers
       ============================================================ */

    private void validateRegisterRequest(RegisterRequest request) {

        if (request == null) {
            throw new BadRequestException("Request cannot be null");
        }

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new BadRequestException("Email is required");
        }

        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new BadRequestException("Password is required");
        }

        if (request.getRole() == null || request.getRole().isBlank()) {
            throw new BadRequestException("Role is required");
        }
    }

    private void validateLoginRequest(LoginRequest request) {

        if (request == null) {
            throw new BadRequestException("Request cannot be null");
        }

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new BadRequestException("Email is required");
        }

        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new BadRequestException("Password is required");
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private Role parseRoleSafely(String roleInput) {
        try {
            return Role.valueOf(roleInput.trim().toUpperCase());
        } catch (Exception e) {
            throw new BadRequestException("Invalid role");
        }
    }

    private void validatePasswordStrength(String password) {

        if (password.length() < 6) {
            throw new BadRequestException("Password must be at least 6 characters");
        }
    }
}