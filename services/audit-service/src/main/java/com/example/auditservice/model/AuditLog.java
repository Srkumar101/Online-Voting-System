package com.example.auditservice.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Document(collection = "audit_logs")
public class AuditLog {
    @Id
    private String id;
    private Instant timestamp = Instant.now();
    private String actorId;
    private String action;
    private String resource;
    private Map<String, Object> metadata;
    private String hash;
    private String eventHash;

    public AuditLog() {}

    public AuditLog(String actorId, String action, String resource, Map<String, Object> metadata, String hash, String eventHash) {
        this.actorId = actorId;
        this.action = action;
        this.resource = resource;
        this.metadata = metadata;
        this.hash = hash;
        this.eventHash = eventHash;
    }

    public String getId() { return id; }
    public Instant getTimestamp() { return timestamp; }
    public String getActorId() { return actorId; }
    public String getAction() { return action; }
    public String getResource() { return resource; }
    public Map<String, Object> getMetadata() { return metadata; }
    public String getHash() { return hash; }
    public String getEventHash() { return eventHash; }
}
