package com.medivault.security;

import com.medivault.model.User;
import com.medivault.model.enums.Role;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;

@Getter
public final class UserPrincipal implements UserDetails, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String email;
    private final String password;
    private final Role role;
    private final Collection<? extends GrantedAuthority> authorities;
    private final boolean enabled;

    private UserPrincipal(Long id,
                          String email,
                          String password,
                          Role role,
                          boolean enabled) {

        this.id = Objects.requireNonNull(id);
        this.email = Objects.requireNonNull(email);
        this.password = Objects.requireNonNull(password);
        this.role = Objects.requireNonNull(role);
        this.enabled = enabled;

        this.authorities = Collections.singletonList(
                new SimpleGrantedAuthority(role.name())
        );
    }

    /* ============================================================
       Factory Method
       ============================================================ */

    public static UserPrincipal fromUser(User user) {

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        return new UserPrincipal(
                user.getId(),
                user.getEmail(),
                user.getPassword(),
                user.getRole(),
                user.isEnabled()
        );
    }

    /* ============================================================
       Spring Security Overrides
       ============================================================ */

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // Extend later if needed
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // Extend later if needed
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Extend later if needed
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    /* ============================================================
       Equality (Important for SecurityContext)
       ============================================================ */

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserPrincipal that = (UserPrincipal) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
