package com.example.voteservice.event;

import java.time.Instant;
import java.util.UUID;

public class VoteEvent {
    private UUID voteId;
    private UUID voterId;
    private UUID electionId;
    private UUID candidateId;
    private Instant castAt;

    public VoteEvent() {}

    public VoteEvent(UUID voteId, UUID voterId, UUID electionId, UUID candidateId, Instant castAt) {
        this.voteId = voteId;
        this.voterId = voterId;
        this.electionId = electionId;
        this.candidateId = candidateId;
        this.castAt = castAt;
    }

    public UUID getVoteId() { return voteId; }
    public UUID getVoterId() { return voterId; }
    public UUID getElectionId() { return electionId; }
    public UUID getCandidateId() { return candidateId; }
    public Instant getCastAt() { return castAt; }
}
