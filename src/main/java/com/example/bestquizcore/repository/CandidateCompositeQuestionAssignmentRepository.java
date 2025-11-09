package com.example.bestquizcore.repository;

import com.example.bestquizcore.entity.CandidateCompositeQuestionAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidateCompositeQuestionAssignmentRepository extends JpaRepository<CandidateCompositeQuestionAssignment, Long> {

    // Load the snapshot of questions included in a specific composite attempt (for submit validation).
    List<CandidateCompositeQuestionAssignment> findAllByAttempt_AttemptId(Long attemptId);
}