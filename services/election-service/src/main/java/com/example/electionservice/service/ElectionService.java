package com.example.electionservice.service;

import com.example.electionservice.entity.Candidate;
import com.example.electionservice.entity.Election;
import com.example.electionservice.repository.CandidateRepository;
import com.example.electionservice.repository.ElectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ElectionService {
    private final ElectionRepository electionRepo;
    private final CandidateRepository candidateRepo;

    public ElectionService(ElectionRepository electionRepo, CandidateRepository candidateRepo) {
        this.electionRepo = electionRepo;
        this.candidateRepo = candidateRepo;
    }

    @Transactional
    public Election createElection(String name, String description, Instant start, Instant end, UUID createdBy) {
        Election e = new Election(name, description, start, end, createdBy);
        return electionRepo.save(e);
    }

    public Optional<Election> findById(UUID id) { return electionRepo.findById(id); }

    @Transactional
    public Candidate addCandidate(UUID electionId, String name, String party, String metadata) {
        Candidate c = new Candidate(electionId, name, party, metadata);
        return candidateRepo.save(c);
    }

    public List<Candidate> listCandidates(UUID electionId) { return candidateRepo.findByElectionId(electionId); }

    @Transactional
    public Optional<Election> changeStatus(UUID electionId, String status) {
        Optional<Election> opt = electionRepo.findById(electionId);
        if (opt.isEmpty()) return Optional.empty();
        Election e = opt.get();
        e.setStatus(status);
        electionRepo.save(e);
        return Optional.of(e);
    }
}
