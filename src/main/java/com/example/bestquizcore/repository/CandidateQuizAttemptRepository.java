package com.example.bestquizcore.repository;

import com.example.bestquizcore.entity.CandidateQuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface CandidateQuizAttemptRepository extends JpaRepository<CandidateQuizAttempt,Long> {
    List<CandidateQuizAttempt> findByCandidateCandidateId(Long candidateId);
    int countByAssignment_Id(Long assignmentId);
}

//hereee doneee
