package com.example.auditservice.repository;

import com.example.auditservice.model.AuditLog;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AuditLogRepository extends MongoRepository<AuditLog, String> {
	java.util.Optional<AuditLog> findTopByOrderByTimestampDesc();
	java.util.Optional<AuditLog> findByEventHash(String eventHash);
}
