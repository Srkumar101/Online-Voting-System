package com.example.electionservice.repository;

import com.example.electionservice.entity.Election;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ElectionRepository extends JpaRepository<Election, UUID> {
}
