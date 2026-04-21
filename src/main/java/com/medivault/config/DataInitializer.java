package com.medivault.config;

import com.medivault.model.User;
import com.medivault.model.enums.Role;
import com.medivault.model.enums.UserStatus;
import com.medivault.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String ADMIN_EMAIL    = "admin@medivault.com";
    private static final String ADMIN_PASSWORD = "admin123";

    @Bean
    public CommandLineRunner seedAdminUser() {
        return args -> {
            if (userRepository.findByEmail(ADMIN_EMAIL).isEmpty()) {

                User admin = User.builder()
                        .email(ADMIN_EMAIL)
                        .password(passwordEncoder.encode(ADMIN_PASSWORD))
                        .role(Role.ROLE_ADMIN)
                        .status(UserStatus.APPROVED)
                        .enabled(true)
                        .build();

                userRepository.save(admin);
                log.info("✅ Default admin created → email: {}", ADMIN_EMAIL);

            } else {
                log.info("ℹ️  Admin account already exists – skipping seed.");
            }
        };
    }
}
