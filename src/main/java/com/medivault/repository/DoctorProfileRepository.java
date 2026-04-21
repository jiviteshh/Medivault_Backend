package com.medivault.repository;

import com.medivault.model.DoctorProfile;
import com.medivault.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, Long> {

    Optional<DoctorProfile> findByUser(User user);

    Optional<DoctorProfile> findByUserId(Long userId);

    boolean existsByUser(User user);

    boolean existsByUserId(Long userId);

    boolean existsByLicenseNumber(String licenseNumber);
}