package com.example.bestquizcore.repository;

import com.example.bestquizcore.entity.AssignmentStatus;
import com.example.bestquizcore.entity.QuizAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.List;

public interface QuizAssignmentRepository extends JpaRepository<QuizAssignment, Long> {

    Optional<QuizAssignment> findFirstByCandidate_CandidateIdAndQuiz_QuizIdAndStatus(
            Long candidateId, Long quizId, AssignmentStatus status
    );
    Optional<QuizAssignment> findTopByCandidate_CandidateIdAndQuiz_QuizIdAndStatusOrderByAssignedAtDesc(
    Long candidateId, Long quizId, AssignmentStatus status
);
    List<QuizAssignment> findAllByCandidate_CandidateIdAndQuiz_QuizIdAndStatusOrderByAssignedAtDesc(
            Long candidateId, Long quizId, AssignmentStatus status
    );
    List<QuizAssignment> findAllByCandidate_CandidateId(Long candidateId);
    List<QuizAssignment> findAllByCandidate_CandidateIdAndStatus(Long candidateId, AssignmentStatus status);
    List<QuizAssignment> findAllByQuiz_QuizId(Long quizId);

    default boolean isWithinWindow(QuizAssignment a, Instant now) {
        return (a.getStartAt() == null || !now.isBefore(a.getStartAt()))
                && (a.getEndAt() == null || !now.isAfter(a.getEndAt()));
    }
}