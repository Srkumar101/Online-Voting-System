package com.example.authservice.repository;

import com.example.authservice.entity.OtpCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OtpRepository extends JpaRepository<OtpCode, UUID> {
    Optional<OtpCode> findTopByUserIdOrderByExpiresAtDesc(UUID userId);
}
