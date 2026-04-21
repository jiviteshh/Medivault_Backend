package com.medivault.security;

import com.medivault.model.User;
import com.medivault.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /* ---------- Login (by email) ---------- */

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = userRepository.findByEmailAndEnabledTrue(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Invalid credentials"
                        )
                );

        return UserPrincipal.fromUser(user);
    }

    /* ---------- JWT validation (by ID) ---------- */

    public UserDetails loadUserById(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found"
                        )
                );

        if (!user.isEnabled()) {
            throw new UsernameNotFoundException("User is disabled");
        }

        return UserPrincipal.fromUser(user);
    }
}
