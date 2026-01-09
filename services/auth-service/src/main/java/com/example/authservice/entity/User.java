package com.example.authservice.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {
    @Id
    @Column(name = "id")
    private UUID id = UUID.randomUUID();

    @Column(name = "email", unique = true)
    private String email;

    @Column(name = "phone", unique = true)
    private String phone;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "national_id_hash", unique = true)
    private String nationalIdHash;

    @Column(name = "verified")
    private boolean verified = false;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    public User() {}

    public User(String email, String phone, String fullName, String nationalIdHash) {
        this.email = email;
        this.phone = phone;
        this.fullName = fullName;
        this.nationalIdHash = nationalIdHash;
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getFullName() { return fullName; }
    public String getNationalIdHash() { return nationalIdHash; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
}
