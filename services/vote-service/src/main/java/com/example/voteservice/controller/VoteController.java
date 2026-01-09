package com.example.voteservice.controller;

import com.example.voteservice.entity.Vote;
import com.example.voteservice.service.VoteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/votes")
public class VoteController {
    private final VoteService voteService;

    public VoteController(VoteService voteService) { this.voteService = voteService; }

    @PostMapping
    public ResponseEntity<?> castVote(@RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
                                      @RequestBody Map<String, String> body,
                                      javax.servlet.http.HttpServletRequest request) {
        Object voterAttr = request.getAttribute("voterId");
        if (voterAttr == null) return ResponseEntity.status(401).body("Missing or invalid JWT token");
        UUID voterId = UUID.fromString(voterAttr.toString());
        UUID electionId = UUID.fromString(body.get("electionId"));
        UUID candidateId = UUID.fromString(body.get("candidateId"));

        Vote vote = voteService.castVote(voterId, electionId, candidateId, idempotencyKey);
        return ResponseEntity.ok(Map.of("voteId", vote.getId(), "status", "ACCEPTED"));
    }
}
