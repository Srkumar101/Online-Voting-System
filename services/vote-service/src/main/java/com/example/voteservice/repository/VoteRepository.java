package com.example.voteservice.repository;

import com.example.voteservice.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface VoteRepository extends JpaRepository<Vote, UUID> {
    Optional<Vote> findByVoterIdAndElectionId(UUID voterId, UUID electionId);
}
