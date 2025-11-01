package com.example.bestquizcore.repository;

import com.example.bestquizcore.entity.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {
}

