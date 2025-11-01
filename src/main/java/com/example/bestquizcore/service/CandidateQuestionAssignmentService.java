package com.example.bestquizcore.service;

import com.example.bestquizcore.entity.Candidate;
import com.example.bestquizcore.entity.CandidateQuestionAssignment;
import com.example.bestquizcore.entity.Question;
import com.example.bestquizcore.entity.QuizSection;
import com.example.bestquizcore.repository.CandidateQuestionAssignmentRepository;
import com.example.bestquizcore.repository.CandidateRepository;
import com.example.bestquizcore.repository.QuestionRepository;
import com.example.bestquizcore.repository.QuizSectionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CandidateQuestionAssignmentService {

    private final CandidateRepository candidateRepository;
    private final QuizSectionRepository sectionRepository;
    private final QuestionRepository questionRepository;
    private final CandidateQuestionAssignmentRepository assignmentRepository;

    @Transactional
    public void assignSpecificQuestionsToCandidate(
            Long candidateId,
            Long sectionId,
            List<Long> questionIds) {
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new IllegalArgumentException("Candidate not found"));
        QuizSection section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new IllegalArgumentException("Section not found"));

        List<Question> questions = questionRepository.findAllById(questionIds);

        // Validate questions belong to the same section
        for (Question q : questions) {
            if (!q.getSection().getSectionId().equals(sectionId)) {
                throw new IllegalArgumentException("Question ID " + q.getQuestionId() + " does not belong to section");
            }
        }

        // Assign questions to candidate
        for (Question q : questions) {
            boolean exists = assignmentRepository.existsByCandidateAndSectionAndQuestion(candidate, section, q);
            if (!exists) {
                CandidateQuestionAssignment assignment = new CandidateQuestionAssignment();
                assignment.setCandidate(candidate);
                assignment.setSection(section);
                assignment.setQuestion(q);
                assignmentRepository.save(assignment);
            }
        }
    }
}

