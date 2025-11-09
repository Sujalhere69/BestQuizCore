package com.example.bestquizcore.service;

import com.example.bestquizcore.dto.*;
import com.example.bestquizcore.entity.*;
import com.example.bestquizcore.repository.*;
import com.example.bestquizcore.service.AttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.stream.Stream;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Transactional
public class AttemptServiceImpl implements AttemptService {

    private final QuizAssignmentRepository assignmentRepo;
    private final CandidateQuizAttemptRepository attemptRepo;
    private final CandidateQuestionAssignmentRepository snapshotRepo;
    private final CandidateAnswerRepository answerRepo;
    private final QuestionRepository questionRepo;
    private final OptionRepository optionRepo;

   @Override
public AttemptStartResponseDTO startAttempt(AttemptStartRequestDTO req) {
    Instant now = Instant.now();

    // Option A: single latest, then verify window
    QuizAssignment assignment = assignmentRepo
            .findTopByCandidate_CandidateIdAndQuiz_QuizIdAndStatusOrderByAssignedAtDesc(
                    req.getCandidateId(), req.getQuizId(), AssignmentStatus.ASSIGNED
            )
            .orElseThrow(() -> new IllegalArgumentException("No active assignment for candidate and quiz"));

    // 2) Check window; if latest is not in window, fall back to any in-window ASSIGNED (newest first)
    boolean withinStart = assignment.getStartAt() == null || !now.isBefore(assignment.getStartAt());
    boolean withinEnd = assignment.getEndAt() == null || !now.isAfter(assignment.getEndAt());
    if (!(withinStart && withinEnd)) {
        List<QuizAssignment> candidates = assignmentRepo
                .findAllByCandidate_CandidateIdAndQuiz_QuizIdAndStatusOrderByAssignedAtDesc(
                        req.getCandidateId(), req.getQuizId(), AssignmentStatus.ASSIGNED);
        assignment = candidates.stream()
                .filter(a -> (a.getStartAt() == null || !now.isBefore(a.getStartAt()))
                        && (a.getEndAt() == null || !now.isAfter(a.getEndAt())))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Assignment not within active time window"));
    }

    // 3) Enforce max attempts
    int taken = attemptRepo.countByAssignment_Id(assignment.getId());
    if (taken >= assignment.getMaxAttempts()) {
        throw new IllegalStateException("Max attempts reached");
    }

    // 4) Collect questions from quiz sections
    List<Question> questions = assignment.getQuiz().getSections() == null
            ? Collections.emptyList()
            : assignment.getQuiz().getSections().stream()
            .filter(Objects::nonNull)
            .flatMap(s -> s.getQuestions() == null ? Stream.<Question>empty() : s.getQuestions().stream())
            .toList();

    if (questions.isEmpty()) {
        throw new IllegalStateException("Quiz has no questions");
    }

    int maxScore = questions.stream()
            .map(q -> q.getMarks() == null ? 0 : q.getMarks())
            .reduce(0, Integer::sum);

    // 5) Create attempt
    CandidateQuizAttempt attempt = new CandidateQuizAttempt();
    attempt.setCandidate(assignment.getCandidate());
    attempt.setQuiz(assignment.getQuiz());
    attempt.setAssignment(assignment);
    attempt.setStatus(AttemptStatus.STARTED);
    attempt.setAttemptNo(taken + 1);
    attempt.setStartedAt(now);
    attempt.setMaxScore(maxScore);
    attempt.setScore(0);
    attempt = attemptRepo.save(attempt);

    // 6) Snapshot questions
    int order = 1;
    for (Question q : questions) {
        CandidateQuestionAssignment snap = new CandidateQuestionAssignment();
        snap.setCandidate(assignment.getCandidate());
        snap.setSection(q.getSection());
        snap.setQuestion(q);
        snap.setAttempt(attempt);
        snap.setOrderNo(order++);
        snapshotRepo.save(snap);
    }

    // 7) Build response
    AttemptStartResponseDTO res = new AttemptStartResponseDTO();
    res.setAttemptId(attempt.getAttemptId());
    res.setQuizId(assignment.getQuiz().getQuizId());
    res.setQuestions(questions.stream().map(this::toQuestionDTO).toList());
    return res;
}
    @Override
    public QuizResultDTO submit(Long attemptId, List<AnswerDTO> answers) {
        Instant now = Instant.now();

        // 1) Load and validate attempt
        CandidateQuizAttempt attempt = attemptRepo.findById(attemptId)
                .orElseThrow(() -> new IllegalArgumentException("Attempt not found"));

        if (attempt.getStatus() != AttemptStatus.STARTED) {
            throw new IllegalStateException("Attempt not open for submission");
        }

        // 2) Load snapshot questions
        List<CandidateQuestionAssignment> snapshot = snapshotRepo.findAllByAttempt_AttemptId(attemptId);
        Set<Long> allowedQuestionIds = snapshot.stream()
                .map(s -> s.getQuestion().getQuestionId())
                .collect(Collectors.toSet());

        // 3) Validate answers
        int total = 0;
        Set<Long> seen = new HashSet<>();

        for (AnswerDTO a : answers) {
            Long qid = a.getQuestionId();
            Long oid = a.getSelectedOptionId();

            if (!allowedQuestionIds.contains(qid)) {
                throw new IllegalArgumentException("Answered question not in snapshot: " + qid);
            }
            if (!seen.add(qid)) {
                throw new IllegalArgumentException("Duplicate answer for question: " + qid);
            }

            var question = questionRepo.findById(qid)
                    .orElseThrow(() -> new IllegalArgumentException("Question not found: " + qid));
            var option = optionRepo.findById(oid)
                    .orElseThrow(() -> new IllegalArgumentException("Option not found: " + oid));

            if (!option.getQuestion().getQuestionId().equals(qid)) {
                throw new IllegalArgumentException("Option does not belong to question: " + qid);
            }

            boolean correct = option.isCorrect();
            int marks = correct ? (question.getMarks() == null ? 0 : question.getMarks()) : 0;

            CandidateAnswer ca = new CandidateAnswer();
            ca.setAttempt(attempt);
            ca.setQuestion(question);
            ca.setSelectedOption(option);
            ca.setCorrect(correct);
            ca.setMarksAwarded(marks);
            answerRepo.save(ca);

            total += marks;
        }

        // 4) Finalize attempt
        attempt.setScore(total);
        attempt.setStatus(AttemptStatus.SUBMITTED);
        attempt.setSubmittedAt(now);
        attemptRepo.save(attempt);

        return new QuizResultDTO(total, attempt.getMaxScore());
    }

    // Map Question -> QuestionDTO (hide isCorrect flags)
    private QuestionDTO toQuestionDTO(Question q) {
        QuestionDTO dto = new QuestionDTO();
        dto.setQuestionId(q.getQuestionId());
        dto.setQuestionText(q.getQuestionText());
        dto.setDifficultyLevel(
                q.getDifficultyLevel() != null ? q.getDifficultyLevel().name() : null
        );
        dto.setMarks(q.getMarks());
        dto.setSectionId(q.getSection() != null ? q.getSection().getSectionId() : null);
        if (q.getOptions() != null) {
            dto.setOptions(q.getOptions().stream().map(o -> {
                OptionDTO od = new OptionDTO();
                od.setOptionId(o.getOptionId());
                od.setLabel(o.getLabel());
                od.setText(o.getText());
                // DO NOT set isCorrect
                return od;
            }).toList());
        }
        return dto;
    }
}