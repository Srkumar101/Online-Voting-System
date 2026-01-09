package com.example.electionservice.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "candidates")
public class Candidate {
    @Id
    @Column(name = "id")
    private UUID id = UUID.randomUUID();

    @Column(name = "election_id", nullable = false)
    private UUID electionId;

    @Column(name = "name")
    private String name;

    @Column(name = "party")
    private String party;

    @Column(name = "metadata")
    private String metadata;

    public Candidate() {}

    public Candidate(UUID electionId, String name, String party, String metadata) {
        this.electionId = electionId;
        this.name = name;
        this.party = party;
        this.metadata = metadata;
    }

    public UUID getId() { return id; }
    public UUID getElectionId() { return electionId; }
    public String getName() { return name; }
    public String getParty() { return party; }
    public String getMetadata() { return metadata; }
}
