package com.example.bestquizcore.repository;
import com.example.bestquizcore.entity.Candidate;
import com.example.bestquizcore.entity.CandidateQuestionAssignment;
import com.example.bestquizcore.entity.Question;
import com.example.bestquizcore.entity.QuizSection;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CandidateQuestionAssignmentRepository extends JpaRepository<CandidateQuestionAssignment, Long> {
    List<CandidateQuestionAssignment> findByCandidateCandidateId(Long candidateId);
    List<CandidateQuestionAssignment> findByCandidateCandidateIdAndSectionSectionId(Long candidateId, Long sectionId);
    List<CandidateQuestionAssignment> findAllByAttempt_AttemptId(Long attemptId);
    boolean existsByCandidateAndSectionAndQuestion(Candidate candidate, QuizSection section, Question question);

}

