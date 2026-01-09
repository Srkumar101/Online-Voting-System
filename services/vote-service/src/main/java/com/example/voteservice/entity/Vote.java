package com.example.voteservice.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "votes", uniqueConstraints = {
        @UniqueConstraint(name = "unique_vote_per_voter", columnNames = {"voter_id", "election_id"}),
        @UniqueConstraint(name = "unique_idempotency", columnNames = {"idempotency_key", "voter_id"})
})
public class Vote {
    @Id
    @Column(name = "id", nullable = false)
    private UUID id = UUID.randomUUID();

    @Column(name = "voter_id", nullable = false)
    private UUID voterId;

    @Column(name = "election_id", nullable = false)
    private UUID electionId;

    @Column(name = "candidate_id", nullable = false)
    private UUID candidateId;

    @Column(name = "cast_at", nullable = false)
    private Instant castAt = Instant.now();

    @Column(name = "idempotency_key")
    private String idempotencyKey;

    public Vote() {}

    public Vote(UUID voterId, UUID electionId, UUID candidateId, String idempotencyKey) {
        this.voterId = voterId;
        this.electionId = electionId;
        this.candidateId = candidateId;
        this.idempotencyKey = idempotencyKey;
    }

    public UUID getId() { return id; }
    public UUID getVoterId() { return voterId; }
    public UUID getElectionId() { return electionId; }
    public UUID getCandidateId() { return candidateId; }
    public Instant getCastAt() { return castAt; }
    public String getIdempotencyKey() { return idempotencyKey; }
}
