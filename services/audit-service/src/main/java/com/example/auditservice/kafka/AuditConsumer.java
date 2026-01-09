package com.example.auditservice.kafka;

import com.example.auditservice.model.AuditLog;
import com.example.auditservice.repository.AuditLogRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.security.MessageDigest;
import java.util.Base64;
import java.util.Map;

@Component
public class AuditConsumer {
    private final AuditLogRepository repo;
    private final KafkaTemplate<String,Object> kafka;

    public AuditConsumer(AuditLogRepository repo, KafkaTemplate<String,Object> kafka) {
        this.repo = repo; this.kafka = kafka;
    }

    @KafkaListener(topics = "audit-events", groupId = "audit-group")
    public void handleAuditEvent(Map<String,Object> payload) {
        try {
            String actorId = (String) payload.get("actorId");
            String action = (String) payload.get("action");
            String resource = (String) payload.get("resource");
            Map<String,Object> metadata = (Map<String,Object>) payload.get("metadata");

            // compute event dedupe hash
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] eventDigest = md.digest(payload.toString().getBytes());
            String eventHash = Base64.getEncoder().encodeToString(eventDigest);

            // dedupe: if eventHash exists, skip
            if (repo.findByEventHash(eventHash).isPresent()) return;

            // compute chained hash using last record
            String prevHash = repo.findTopByOrderByTimestampDesc().map(a -> a.getHash()).orElse("");
            String composite = prevHash + actorId + action + resource + metadata.toString();
            byte[] digest = md.digest(composite.getBytes());
            String hash = Base64.getEncoder().encodeToString(digest);

            AuditLog log = new AuditLog(actorId, action, resource, metadata, hash, eventHash);
            repo.save(log);
        } catch (Exception ex) {
            // DefaultErrorHandler configured will handle retries and DLQ publishing
            throw new RuntimeException(ex);
        }
    }
}
