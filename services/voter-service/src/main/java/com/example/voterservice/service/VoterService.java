package com.example.voterservice.service;

import com.example.voterservice.entity.Voter;
import com.example.voterservice.repository.VoterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class VoterService {
    private final VoterRepository repo;

    public VoterService(VoterRepository repo) { this.repo = repo; }

    @Transactional
    public Voter createIfNotExists(Voter voter) {
        Optional<Voter> existing = repo.findByNationalIdHash(voter.getNationalIdHash());
        if (existing.isPresent()) return existing.get();
        return repo.save(voter);
    }

    public Optional<Voter> findById(java.util.UUID id) { return repo.findById(id); }
}
