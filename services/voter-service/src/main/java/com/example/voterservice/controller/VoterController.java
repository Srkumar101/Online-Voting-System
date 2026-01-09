package com.example.voterservice.controller;

import com.example.voterservice.entity.Voter;
import com.example.voterservice.service.VoterService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/voters")
public class VoterController {
    private final VoterService voterService;

    public VoterController(VoterService voterService) { this.voterService = voterService; }

    @PostMapping
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        Voter v = new Voter(body.get("nationalIdHash"), body.get("fullName"), body.get("email"), body.get("phone"));
        Voter created = voterService.createIfNotExists(v);
        return ResponseEntity.ok(Map.of("voterId", created.getId(), "verified", created.isVerified()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getVoter(@PathVariable String id) {
        return voterService.findById(java.util.UUID.fromString(id))
                .map(v -> ResponseEntity.ok(Map.of("voterId", v.getId(), "verified", v.isVerified())))
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "not_found")));
    }
}
