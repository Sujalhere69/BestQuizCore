package com.example.bestquizcore.service;

import com.example.bestquizcore.dto.*;
import com.example.bestquizcore.entity.*;
import com.example.bestquizcore.mapper.QuestionMapper;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;
import com.example.bestquizcore.repository.CandidateRepository;
import com.example.bestquizcore.repository.CompositeAssignmentItemRepository;
import com.example.bestquizcore.repository.CompositeAssignmentRepository;
import com.example.bestquizcore.repository.DomainRepository;
import com.example.bestquizcore.repository.QuestionRepository;
import com.example.bestquizcore.repository.QuizRepository;
import com.example.bestquizcore.repository.QuizSectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class CompositeAssignmentServiceImpl implements CompositeAssignmentService {

    private final CompositeAssignmentRepository compositeRepo;
    private final CompositeAssignmentItemRepository itemRepo;

    private final CandidateRepository candidateRepo;
    private final DomainRepository domainRepo;               // Repo for Domain
    private final QuizRepository quizRepo;
    private final QuizSectionRepository sectionRepo;         // Repo for QuizSection
    private final QuestionRepository questionRepo;

    @Override
    public CompositeAssignmentResponseDTO assign(Long candidateId, CompositeAssignmentRequestDTO req) {
        // 1) Load principal entities (candidate, domain). Fail fast if not found.
        Candidate candidate = candidateRepo.findById(candidateId)
                .orElseThrow(() -> new IllegalArgumentException("Candidate not found: " + candidateId));
        Domain domain = domainRepo.findById(req.getDomainId())
                .orElseThrow(() -> new IllegalArgumentException("Domain not found: " + req.getDomainId()));

        // 2) Validate time window if both bounds provided.
        if (req.getStartAt() != null && req.getEndAt() != null && req.getStartAt().isAfter(req.getEndAt())) {
            throw new IllegalArgumentException("startAt cannot be after endAt");
        }

        // 3) Prepare items. If none provided, expand to "all quizzes in the domain".
        List<CompositeAssignItemDTO> items = (req.getItems() == null) ? List.of() : req.getItems();
        if (items.isEmpty()) {
            // Find all quizzes tied to this domain
            List<Quiz> quizzes = quizRepo.findByDomainDomainId(domain.getDomainId());
            if (quizzes.isEmpty()) {
                throw new IllegalArgumentException("No quizzes in domain: " + domain.getDomainId());
            }
            // Convert each quiz into a quiz-level item
            items = quizzes.stream()
                    .map(q -> CompositeAssignItemDTO.builder().quizId(q.getQuizId()).build())
                    .toList();
        }

        // 4) Create and save the composite assignment header
        CompositeAssignment composite = CompositeAssignment.builder()
                .candidate(candidate)
                .domain(domain)
                .assignedAt(Instant.now())
                .startAt(req.getStartAt())
                .endAt(req.getEndAt())
                .maxAttempts(req.getMaxAttempts() == null ? 1 : req.getMaxAttempts())
                .status(AssignmentStatus.ASSIGNED)
                .build();
        composite = compositeRepo.save(composite);

        // 5) Validate each item (domain→quiz→section→question), dedupe by a stable key
        Set<String> seen = new HashSet<>();                 // to avoid duplicate items
        List<CompositeAssignmentItem> toSave = new ArrayList<>();

        for (CompositeAssignItemDTO it : items) {
            Long quizId = it.getQuizId();
            Long sectionId = it.getSectionId();
            Long questionId = it.getQuestionId();

            // Require quizId for any item
            if (quizId == null) {
                throw new IllegalArgumentException("item.quizId is required");
            }

            // Load quiz and ensure it belongs to the same domain
            Quiz quiz = quizRepo.findById(quizId)
                    .orElseThrow(() -> new IllegalArgumentException("Quiz not found: " + quizId));
            if (!quiz.getDomain().getDomainId().equals(domain.getDomainId())) {
                throw new IllegalArgumentException("Quiz " + quizId + " not in domain " + domain.getDomainId());
            }

            // If sectionId provided, load and ensure it belongs to the quiz
            QuizSection section = null;
            if (sectionId != null) {
                section = sectionRepo.findById(sectionId)
                        .orElseThrow(() -> new IllegalArgumentException("Section not found: " + sectionId));
                if (!Objects.equals(section.getQuiz().getQuizId(), quizId)) {
                    throw new IllegalArgumentException("Section " + sectionId + " not in quiz " + quizId);
                }
            }

            // If questionId provided, load and ensure it belongs to the section (and thus the quiz)
            Question question = null;
            if (questionId != null) {
                question = questionRepo.findById(questionId)
                        .orElseThrow(() -> new IllegalArgumentException("Question not found: " + questionId));
                if (section == null || !Objects.equals(question.getSection().getSectionId(), sectionId)) {
                    throw new IllegalArgumentException("Question " + questionId + " not in section " + sectionId);
                }
            }

            // Build a dedupe key by granularity:
            // - Question-level: QTN:quizId:sectionId:questionId
            // - Section-level:  SEC:quizId:sectionId
            // - Quiz-level:     QUIZ:quizId
            String key = (question != null)
                    ? ("QTN:" + quizId + ":" + sectionId + ":" + questionId)
                    : (section != null ? ("SEC:" + quizId + ":" + sectionId) : ("QUIZ:" + quizId));

            // Skip duplicates
            if (!seen.add(key)) {
                continue;
            }

            // Build item row: set composite (FK) and whichever target applies
            CompositeAssignmentItem row = CompositeAssignmentItem.builder()
                    .composite(composite)
                    .quiz(quiz)            // always set quiz
                    .section(section)      // null for quiz-level
                    .question(question)    // null for quiz/section-level
                    .build();

            toSave.add(row);
        }

        // 6) Protect against ending up with an empty item list
        if (toSave.isEmpty()) {
            throw new IllegalArgumentException("No valid items to assign");
        }

        // 7) Persist items
        itemRepo.saveAll(toSave);

        // 8) Build a summary response with counts by granularity
        int quizCount = (int) toSave.stream()
                .filter(i -> i.getSection() == null && i.getQuestion() == null)
                .count();
        int sectionCount = (int) toSave.stream()
                .filter(i -> i.getSection() != null && i.getQuestion() == null)
                .count();
        int questionCount = (int) toSave.stream()
                .filter(i -> i.getQuestion() != null)
                .count();

        return CompositeAssignmentResponseDTO.builder()
                .id(composite.getId())
                .candidateId(candidate.getCandidateId())
                .domainId(domain.getDomainId())
                .assignedAt(composite.getAssignedAt())
                .startAt(composite.getStartAt())
                .endAt(composite.getEndAt())
                .maxAttempts(composite.getMaxAttempts())
                .status(composite.getStatus().name())
                .quizItemCount(quizCount)
                .sectionItemCount(sectionCount)
                .questionItemCount(questionCount)
                .build();
    }

    @Override
    public List<CompositeAssignmentResponseDTO> list(Long candidateId, AssignmentStatus status) {
        List<CompositeAssignment> composites = (status == null)
                ? compositeRepo.findAllByCandidate_CandidateIdOrderByAssignedAtDesc(candidateId)
                : compositeRepo.findAllByCandidate_CandidateIdAndStatusOrderByAssignedAtDesc(candidateId, status);

        List<CompositeAssignmentResponseDTO> result = new ArrayList<>();
        for (CompositeAssignment composite : composites) {
            List<CompositeAssignmentItem> items = itemRepo.findAllByComposite_Id(composite.getId());
            int quizCount = (int) items.stream().filter(i -> i.getSection() == null && i.getQuestion() == null).count();
            int sectionCount = (int) items.stream().filter(i -> i.getSection() != null && i.getQuestion() == null).count();
            int questionCount = (int) items.stream().filter(i -> i.getQuestion() != null).count();

            result.add(
                    CompositeAssignmentResponseDTO.builder()
                            .id(composite.getId())
                            .candidateId(composite.getCandidate().getCandidateId())
                            .domainId(composite.getDomain().getDomainId())
                            .assignedAt(composite.getAssignedAt())
                            .startAt(composite.getStartAt())
                            .endAt(composite.getEndAt())
                            .maxAttempts(composite.getMaxAttempts())
                            .status(composite.getStatus().name())
                            .quizItemCount(quizCount)
                            .sectionItemCount(sectionCount)
                            .questionItemCount(questionCount)
                            .build()
            );
        }
        return result;
    }

    @Override
    @Transactional
    public BulkAssignmentResponseDTO bulkAssign(BulkAssignmentRequestDTO bulkRequest) {
        if (bulkRequest.getCandidateIds() == null || bulkRequest.getCandidateIds().isEmpty()) {
            throw new IllegalArgumentException("At least one candidate ID is required");
        }
        
        if (bulkRequest.getDomainId() == null) {
            throw new IllegalArgumentException("Domain ID is required");
        }

        BulkAssignmentResponseDTO.BulkAssignmentResponseDTOBuilder responseBuilder = BulkAssignmentResponseDTO.builder()
                .totalAssignments(bulkRequest.getCandidateIds().size())
                .successfulAssignments(0)
                .failedAssignments(0);

        List<BulkAssignmentResponseDTO.AssignmentResult> results = new ArrayList<>();

        // Convert bulk request to individual assignment requests
        CompositeAssignmentRequestDTO assignmentRequest = CompositeAssignmentRequestDTO.builder()
                .domainId(bulkRequest.getDomainId())
                .startAt(bulkRequest.getStartAt())
                .endAt(bulkRequest.getEndAt())
                .maxAttempts(bulkRequest.getMaxAttempts())
                .items(bulkRequest.getItems())
                .build();

        // Process each candidate
        for (Long candidateId : bulkRequest.getCandidateIds()) {
            BulkAssignmentResponseDTO.AssignmentResult.AssignmentResultBuilder resultBuilder = 
                    BulkAssignmentResponseDTO.AssignmentResult.builder()
                            .candidateId(candidateId);

            try {
                // Reuse the existing assign method for each candidate
                CompositeAssignmentResponseDTO assignment = assign(candidateId, assignmentRequest);
                
                results.add(resultBuilder
                        .success(true)
                        .message("Assignment created successfully")
                        .assignmentId(assignment.getId())
                        .build());
                
                responseBuilder.successfulAssignments(responseBuilder.build().getSuccessfulAssignments() + 1);
            } catch (Exception e) {
                results.add(resultBuilder
                        .success(false)
                        .message("Failed to create assignment: " + e.getMessage())
                        .build());
                
                responseBuilder.failedAssignments(responseBuilder.build().getFailedAssignments() + 1);
            }
        }

        return responseBuilder.results(results).build();
    }

    @Override
    @Transactional
    public void deleteAssignment(Long assignmentId) {
        // First delete all related assignment items
        itemRepo.deleteAllByComposite_Id(assignmentId);
        
        // Then delete the assignment itself
        compositeRepo.deleteById(assignmentId);
    }

    @Override
    @Transactional(readOnly = true)
    public AssignedQuestionsResponseDTO getAssignedQuestions(Long assignmentId) {
        // 1) Load the composite assignment
        CompositeAssignment assignment = compositeRepo.findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found: " + assignmentId));

        // 2) Load all items for this assignment
        List<CompositeAssignmentItem> items = itemRepo.findAllByComposite_Id(assignmentId);
        
        // 3) Collect all unique questions
        Set<Question> uniqueQuestions = new HashSet<>();
        
        for (CompositeAssignmentItem item : items) {
            if (item.getQuestion() != null) {
                // Direct question assignment
                uniqueQuestions.add(item.getQuestion());
            } else if (item.getSection() != null) {
                // All questions from section
                if (item.getSection().getQuestions() != null) {
                    uniqueQuestions.addAll(item.getSection().getQuestions());
                }
            } else if (item.getQuiz() != null) {
                // All questions from all sections in quiz
                if (item.getQuiz().getSections() != null) {
                    for (QuizSection section : item.getQuiz().getSections()) {
                        if (section.getQuestions() != null) {
                            uniqueQuestions.addAll(section.getQuestions());
                        }
                    }
                }
            }
        }

        // 4) Convert to DTOs
        List<QuestionDTO> questionDTOs = uniqueQuestions.stream()
                .map(question -> {
                    QuestionDTO dto = new QuestionDTO();
                    dto.setQuestionId(question.getQuestionId());
                    dto.setQuestionText(question.getQuestionText());
                    dto.setDifficultyLevel(question.getDifficultyLevel().name());
                    dto.setMarks(question.getMarks());
                    dto.setSectionId(question.getSection().getSectionId());
                    return dto;
                })
                .collect(Collectors.toList());

        // 5) Build and return response
        return AssignedQuestionsResponseDTO.builder()
                .assignmentId(assignment.getId())
                .candidateId(assignment.getCandidate().getCandidateId())
                .candidateName(assignment.getCandidate().getName())
                .domainId(assignment.getDomain().getDomainId())
                .domainName(assignment.getDomain().getName())
                .questions(questionDTOs)
                .build();
    }
}