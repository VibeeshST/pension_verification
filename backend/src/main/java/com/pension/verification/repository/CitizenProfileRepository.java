package com.pension.verification.repository;

import com.pension.verification.entity.CitizenProfile;
import com.pension.verification.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CitizenProfileRepository extends JpaRepository<CitizenProfile, Long> {
    Optional<CitizenProfile> findByUser(User user);
    Optional<CitizenProfile> findByUserId(Long userId);
}
