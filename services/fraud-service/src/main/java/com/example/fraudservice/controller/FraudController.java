package com.example.fraudservice.controller;

import com.example.fraudservice.model.FraudEvent;
import com.example.fraudservice.repository.FraudEventRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/fraud")
public class FraudController {
    private final FraudEventRepository repo;

    public FraudController(FraudEventRepository repo) { this.repo = repo; }

    @PostMapping("/events")
    public ResponseEntity<?> receiveEvent(@RequestBody FraudEvent event) {
        FraudEvent saved = repo.save(event);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/events")
    public ResponseEntity<?> list() {
        List<FraudEvent> all = repo.findAll();
        return ResponseEntity.ok(all);
    }
}
