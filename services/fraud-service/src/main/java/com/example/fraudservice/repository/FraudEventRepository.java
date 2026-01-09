package com.example.fraudservice.repository;

import com.example.fraudservice.model.FraudEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FraudEventRepository extends MongoRepository<FraudEvent, String> {
	java.util.Optional<FraudEvent> findByEventHash(String eventHash);
}
