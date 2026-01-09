package com.example.voterservice.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "voters")
public class Voter {
    @Id
    @Column(name = "id")
    private UUID id = UUID.randomUUID();

    @Column(name = "national_id_hash", unique = true)
    private String nationalIdHash;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "email", unique = true)
    private String email;

    @Column(name = "phone", unique = true)
    private String phone;

    @Column(name = "verified")
    private boolean verified = false;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    public Voter() {}

    public Voter(String nationalIdHash, String fullName, String email, String phone) {
        this.nationalIdHash = nationalIdHash;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }

    public UUID getId() { return id; }
    public String getNationalIdHash() { return nationalIdHash; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
}
