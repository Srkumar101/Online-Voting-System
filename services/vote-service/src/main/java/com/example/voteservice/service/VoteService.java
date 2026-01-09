package com.example.voteservice.service;

import com.example.voteservice.entity.Vote;
import com.example.voteservice.event.EventPublisher;
import com.example.voteservice.event.VoteEvent;
import com.example.voteservice.repository.VoteRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class VoteService {
    private final VoteRepository repo;
    private final EventPublisher publisher;

    public VoteService(VoteRepository repo, EventPublisher publisher) { this.repo = repo; this.publisher = publisher; }

    @Transactional
    public Vote castVote(UUID voterId, UUID electionId, UUID candidateId, String idempotencyKey) {
        Optional<Vote> existing = repo.findByVoterIdAndElectionId(voterId, electionId);
        if (existing.isPresent()) {
            return existing.get();
        }

        Vote vote = new Vote(voterId, electionId, candidateId, idempotencyKey);
        try {
            Vote saved = repo.save(vote);
            // Publish events (best-effort). Production: use Kafka/MSK or SQS.
            VoteEvent event = new VoteEvent(saved.getId(), saved.getVoterId(), saved.getElectionId(), saved.getCandidateId(), Instant.now());
            Map<String,Object> audit = Map.of(
                    "actorId", saved.getVoterId().toString(),
                    "action", "VOTE_CAST",
                    "resource", saved.getElectionId().toString(),
                    "metadata", Map.of("voteId", saved.getId().toString())
            );
            try {
                // publish into Kafka topics for auditing and fraud detection
                // VoteProducer ensures async, durable publish to broker
                // Bean will be discovered; use publisher fallback if Kafka not available
                org.springframework.context.ApplicationContext ctx = org.springframework.web.context.ContextLoader.getCurrentWebApplicationContext();
                if (ctx != null && ctx.containsBean("voteProducer")) {
                    com.example.voteservice.kafka.VoteProducer kp = ctx.getBean(com.example.voteservice.kafka.VoteProducer.class);
                    kp.publishVote(event);
                    kp.publishAudit(audit);
                    kp.publishFraud(event);
                } else {
                    publisher.publishToAudit(audit);
                    publisher.publishToFraud(event);
                }
            } catch (Throwable t) {
                // best-effort: fallback to HTTP publisher
                publisher.publishToAudit(audit);
                publisher.publishToFraud(event);
            }
            return saved;
        } catch (DataIntegrityViolationException ex) {
            // Unique constraint triggered: someone already voted concurrently
            return repo.findByVoterIdAndElectionId(voterId, electionId).orElseThrow(() -> ex);
        }
    }
}
