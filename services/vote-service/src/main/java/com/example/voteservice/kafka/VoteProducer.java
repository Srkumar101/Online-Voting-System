package com.example.voteservice.kafka;

import com.example.voteservice.event.VoteEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class VoteProducer {
    private final KafkaTemplate<String, Object> kafka;

    public VoteProducer(KafkaTemplate<String, Object> kafka) { this.kafka = kafka; }

    public void publishVote(VoteEvent event) {
        kafka.send("vote-events", event.getVoteId().toString(), event);
    }

    public void publishAudit(Object auditPayload) {
        kafka.send("audit-events", null, auditPayload);
    }

    public void publishFraud(Object fraudPayload) {
        kafka.send("fraud-events", null, fraudPayload);
    }
}
