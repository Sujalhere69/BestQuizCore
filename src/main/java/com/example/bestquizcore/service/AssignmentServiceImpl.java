package com.example.bestquizcore.service;

import com.example.bestquizcore.dto.AssignmentRequestDTO;
import com.example.bestquizcore.dto.AssignmentResponseDTO;
import com.example.bestquizcore.entity.AssignmentStatus;
import com.example.bestquizcore.entity.Candidate;
import com.example.bestquizcore.entity.Quiz;
import com.example.bestquizcore.entity.QuizAssignment;
import com.example.bestquizcore.repository.CandidateRepository;
import com.example.bestquizcore.repository.QuizAssignmentRepository;
import com.example.bestquizcore.repository.QuizRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional
public class AssignmentServiceImpl implements AssignmentService {
    private final QuizAssignmentRepository assignmentRepo;
    private final CandidateRepository candidateRepo;
    private final QuizRepository quizRepo;

    @Override
    public AssignmentResponseDTO assign(AssignmentRequestDTO req){
        Candidate candidate =candidateRepo.findById(req.getCandidateId())
                .orElseThrow(()-> new IllegalArgumentException("candidate id not found"));
        Quiz quiz = quizRepo.findById(req.getQuizId())
                .orElseThrow(()-> new IllegalArgumentException("quiz id not found"));

        // 2) Validate window
        if (req.getStartAt() != null && req.getEndAt() != null && req.getStartAt().isAfter(req.getEndAt())) {
            throw new IllegalArgumentException("startAt cannot be after endAt");
        }

        //reject if active assignment already exist and is within window
        assignmentRepo.findFirstByCandidate_CandidateIdAndQuiz_QuizIdAndStatus(req.getCandidateId(), req.getQuizId(), AssignmentStatus.ASSIGNED)
                .ifPresent(existing ->{
                   Instant now = Instant.now();
                    boolean active = (existing.getStartAt() == null || !now.isBefore(existing.getStartAt()))
                            && (existing.getEndAt() == null || !now.isAfter(existing.getEndAt()));
                    if (active) {
                        throw new IllegalStateException("Active assignment already exists");
                    }      });
        // 4) Create and save assignment
        QuizAssignment assignment = QuizAssignment.builder()
                .candidate(candidate)
                .quiz(quiz)
                .assignedAt(Instant.now())
                .startAt(req.getStartAt())
                .endAt(req.getEndAt())
                .maxAttempts(req.getMaxAttempts() == null ? 1 : req.getMaxAttempts())
                .status(AssignmentStatus.ASSIGNED)
                .build();

        assignment = assignmentRepo.save(assignment);

        // 5) Map to response
        AssignmentResponseDTO res = new AssignmentResponseDTO();
        res.setId(assignment.getId());
        res.setCandidateId(candidate.getCandidateId());
        res.setQuizId(quiz.getQuizId());
        res.setAssignedAt(assignment.getAssignedAt());
        res.setStartAt(assignment.getStartAt());
        res.setEndAt(assignment.getEndAt());
        res.setMaxAttempts(assignment.getMaxAttempts());
        res.setStatus(assignment.getStatus());
        return res;
    }
    @Override
    public void revoke(Long assignmentId) {
        QuizAssignment assignment = assignmentRepo.findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found"));
        assignment.setStatus(AssignmentStatus.REVOKED);
        assignmentRepo.save(assignment);
    }


    @Override
    public List<AssignmentResponseDTO> listAssignments(Long candidateId, AssignmentStatus status) {
        List<QuizAssignment> list = (status == null)
                ? assignmentRepo.findAllByCandidate_CandidateId(candidateId)
                : assignmentRepo.findAllByCandidate_CandidateIdAndStatus(candidateId, status);

        return list.stream().map(this::toDto).toList();
    }

    private AssignmentResponseDTO toDto(QuizAssignment a) {
        return AssignmentResponseDTO.builder()
                .id(a.getId())
                .candidateId(a.getCandidate().getCandidateId())
                .quizId(a.getQuiz().getQuizId())
                .assignedAt(a.getAssignedAt())
                .startAt(a.getStartAt())
                .endAt(a.getEndAt())
                .maxAttempts(a.getMaxAttempts())
                .status(a.getStatus())
                .build();
    }


}
