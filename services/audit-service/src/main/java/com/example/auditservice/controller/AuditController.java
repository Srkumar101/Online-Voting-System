package com.example.auditservice.controller;

import com.example.auditservice.model.AuditLog;
import com.example.auditservice.repository.AuditLogRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/audit")
public class AuditController {
    private final AuditLogRepository repo;

    public AuditController(AuditLogRepository repo) { this.repo = repo; }

    @PostMapping("/logs")
    public ResponseEntity<?> writeLog(@RequestBody AuditLog log) {
        AuditLog saved = repo.save(log);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/logs")
    public ResponseEntity<?> list() {
        List<AuditLog> all = repo.findAll();
        return ResponseEntity.ok(all);
    }
}
