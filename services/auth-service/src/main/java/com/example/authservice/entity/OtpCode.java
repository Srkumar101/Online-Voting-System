package com.example.authservice.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "otps", indexes = {@Index(name = "idx_user", columnList = "user_id")})
public class OtpCode {
    @Id
    @Column(name = "id")
    private UUID id = UUID.randomUUID();

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "code", nullable = false)
    private String code;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    public OtpCode() {}

    public OtpCode(UUID userId, String code, Instant expiresAt) {
        this.userId = userId;
        this.code = code;
        this.expiresAt = expiresAt;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getCode() { return code; }
    public Instant getExpiresAt() { return expiresAt; }
}
