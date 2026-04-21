package com.medivault.repository;

import com.medivault.model.User;
import com.medivault.model.enums.Role;
import com.medivault.model.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    /* ---------- Authentication ---------- */

    Optional<User> findByEmail(String email);

    Optional<User> findByEmailAndEnabledTrue(String email);

    /* ---------- Validation ---------- */

    boolean existsByEmail(String email);

    boolean existsByEmailAndRole(String email, Role role);

    /* ---------- Role-based queries ---------- */

    List<User> findAllByRole(Role role);

    List<User> findAllByRoleAndEnabledTrue(Role role);

    /* ---------- Admin controls ---------- */

    List<User> findAllByEnabled(boolean enabled);

    List<User> findAllByRoleAndStatus(Role role, UserStatus status);
}