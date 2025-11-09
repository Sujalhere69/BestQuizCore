package com.example.bestquizcore.repository;

import com.example.bestquizcore.entity.CandidateCompositeAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateCompositeAnswerRepository extends JpaRepository<CandidateCompositeAnswer, Long> {
    // Basic CRUD; answers are saved during submit.
}