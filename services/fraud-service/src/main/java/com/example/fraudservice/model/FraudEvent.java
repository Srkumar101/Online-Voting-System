package com.example.fraudservice.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.UUID;

@Document(collection = "fraud_events")
public class FraudEvent {
    @Id
    private String id;
    private Instant timestamp = Instant.now();
    private UUID voterId;
    private UUID electionId;
    private String reason;
    private double score;
    private String details;
    private String eventHash;

    public FraudEvent() {}

    public FraudEvent(UUID voterId, UUID electionId, String reason, double score, String details) {
        this.voterId = voterId;
        this.electionId = electionId;
        this.reason = reason;
        this.score = score;
        this.details = details;
    }

    public String getEventHash() { return eventHash; }

    public String getId() { return id; }
    public Instant getTimestamp() { return timestamp; }
    public UUID getVoterId() { return voterId; }
    public UUID getElectionId() { return electionId; }
    public String getReason() { return reason; }
    public double getScore() { return score; }
    public String getDetails() { return details; }
}
