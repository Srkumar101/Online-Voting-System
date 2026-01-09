package com.example.electionservice.controller;

import com.example.electionservice.entity.Candidate;
import com.example.electionservice.entity.Election;
import com.example.electionservice.service.ElectionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/elections")
public class ElectionController {
    private final ElectionService electionService;

    public ElectionController(ElectionService electionService) { this.electionService = electionService; }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        String desc = body.get("description");
        Instant start = body.get("startTime") != null ? Instant.parse(body.get("startTime")) : Instant.now();
        Instant end = body.get("endTime") != null ? Instant.parse(body.get("endTime")) : null;
        UUID createdBy = body.get("createdBy") != null ? UUID.fromString(body.get("createdBy")) : null;
        Election e = electionService.createElection(name, desc, start, end, createdBy);
        return ResponseEntity.ok(Map.of("electionId", e.getId(), "status", e.getStatus()));
    }

    @PostMapping("/{id}/candidates")
    public ResponseEntity<?> addCandidate(@PathVariable String id, @RequestBody Map<String, String> body) {
        UUID electionId = UUID.fromString(id);
        Candidate c = electionService.addCandidate(electionId, body.get("name"), body.get("party"), body.get("metadata"));
        return ResponseEntity.ok(Map.of("candidateId", c.getId()));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> changeStatus(@PathVariable String id, @RequestBody Map<String, String> body) {
        UUID electionId = UUID.fromString(id);
        String status = body.get("status");
        Optional<Election> opt = electionService.changeStatus(electionId, status);
        return opt.map(e -> ResponseEntity.ok(Map.of("electionId", e.getId(), "status", e.getStatus())))
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "not_found")));
    }
}
