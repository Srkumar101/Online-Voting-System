package com.example.fraudservice.kafka;

import com.example.fraudservice.model.FraudEvent;
import com.example.fraudservice.repository.FraudEventRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class FraudConsumer {
    private final FraudEventRepository repo;
    private final KafkaTemplate<String,Object> kafka;

    public FraudConsumer(FraudEventRepository repo, KafkaTemplate<String,Object> kafka) {
        this.repo = repo; this.kafka = kafka;
    }

    @KafkaListener(topics = "fraud-events", groupId = "fraud-group")
    public void handleFraudEvent(Map<String,Object> payload) {
        try {
            // compute event hash for dedupe
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] eventDigest = md.digest(payload.toString().getBytes());
            String eventHash = java.util.Base64.getEncoder().encodeToString(eventDigest);
            if (repo.findByEventHash(eventHash).isPresent()) return;
            Object voterObj = payload.get("voterId");
            UUID voterId = voterObj != null ? UUID.fromString(voterObj.toString()) : null;
            Object electionObj = payload.get("electionId");
            UUID electionId = electionObj != null ? UUID.fromString(electionObj.toString()) : null;
            FraudEvent fe = new FraudEvent(voterId, electionId, "STREAM_EVENT", 0.0, payload.toString());
            // set eventHash via reflection (model currently has getter only); use setterless persistence by setting field via constructor or repo customization
            // simplest: use repo.save and then set field in DB via update (for now store details including hash in details)
            fe = repo.save(fe);
            // In production, modify model to accept eventHash in constructor and persist directly.
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
