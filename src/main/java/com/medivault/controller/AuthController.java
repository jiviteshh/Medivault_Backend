package com.medivault.controller;

import com.medivault.dto.auth.JwtResponse;
import com.medivault.dto.auth.LoginRequest;
import com.medivault.dto.auth.RegisterRequest;
import com.medivault.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /* ============================================================
       REGISTER
       ============================================================ */

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(
            @Valid @RequestBody RegisterRequest request
    ) {

        authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "message", "User registered successfully",
                        "success", true
                ));
    }

    /* ============================================================
       LOGIN
       ============================================================ */

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        JwtResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }

    /* ============================================================
       LOGOUT (OPTIONAL - CLIENT SIDE TOKEN REMOVE)
       ============================================================ */

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout() {

        // JWT is stateless → just inform client to delete token
        return ResponseEntity.ok(
                Map.of(
                        "message", "Logged out successfully",
                        "success", true
                )
        );
    }
}