package com.example.bestquizcore.service;
import com.example.bestquizcore.dto.AnswerDTO;
import com.example.bestquizcore.dto.AttemptHistoryDTO;
import com.example.bestquizcore.dto.CompositeAttemptStartRequestDTO;
import com.example.bestquizcore.dto.CompositeAttemptStartResponseDTO;
import com.example.bestquizcore.dto.OptionDTO;
import com.example.bestquizcore.dto.QuestionDTO;
import com.example.bestquizcore.dto.QuizResultDTO;
import com.example.bestquizcore.entity.AttemptStatus;
import com.example.bestquizcore.entity.CandidateCompositeAnswer;
import com.example.bestquizcore.entity.CandidateCompositeAttempt;
import com.example.bestquizcore.entity.CandidateCompositeQuestionAssignment;
import com.example.bestquizcore.entity.CompositeAssignment;
import com.example.bestquizcore.entity.CompositeAssignmentItem;
import com.example.bestquizcore.entity.Option;
import com.example.bestquizcore.entity.Question;
import com.example.bestquizcore.repository.CandidateCompositeAnswerRepository;
import com.example.bestquizcore.repository.CandidateCompositeAttemptRepository;
import com.example.bestquizcore.repository.CandidateCompositeQuestionAssignmentRepository;
import com.example.bestquizcore.repository.CompositeAssignmentItemRepository;
import com.example.bestquizcore.repository.CompositeAssignmentRepository;
import com.example.bestquizcore.repository.OptionRepository;
import com.example.bestquizcore.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
@Transactional
public class CompositeAttemptServiceImpl implements CompositeAttemptService {

    private final CompositeAssignmentRepository compositeRepo;
    private final CompositeAssignmentItemRepository itemRepo;

    private final CandidateCompositeAttemptRepository attemptRepo;
    private final CandidateCompositeQuestionAssignmentRepository snapshotRepo;
    private final CandidateCompositeAnswerRepository answerRepo;

    private final QuestionRepository questionRepo;
    private final OptionRepository optionRepo;

    @Override
    public List<AttemptHistoryDTO> getAttemptHistory(Long candidateId) {
        return attemptRepo.findByCandidate_CandidateIdOrderByStartedAtDesc(candidateId)
                .stream()
                .map(attempt -> AttemptHistoryDTO.builder()
                        .attemptId(attempt.getAttemptId())
                        .startedAt(attempt.getStartedAt())
                        .completedAt(attempt.getSubmittedAt())
                        .score((double) attempt.getScore())
                        .status(attempt.getStatus().name())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public CompositeAttemptStartResponseDTO start(CompositeAttemptStartRequestDTO req) {
        Instant now = Instant.now();

        // 1) Load composite assignment
        CompositeAssignment composite = compositeRepo.findById(req.getCompositeAssignmentId())
                .orElseThrow(() -> new IllegalArgumentException("Composite assignment not found: " + req.getCompositeAssignmentId()));

        // 2) Enforce time window
        boolean withinStart = composite.getStartAt() == null || !now.isBefore(composite.getStartAt());
        boolean withinEnd = composite.getEndAt() == null || !now.isAfter(composite.getEndAt());
        if (!(withinStart && withinEnd)) {
            throw new IllegalStateException("Composite assignment not within active time window");
        }

        // 3) Enforce max attempts
        int taken = attemptRepo.countByComposite_Id(composite.getId());
        if (taken >= composite.getMaxAttempts()) {
            throw new IllegalStateException("Max attempts reached");
        }

        // 4) Expand items → de-duplicated question IDs
        List<CompositeAssignmentItem> items = itemRepo.findAllByComposite_Id(composite.getId());
        Set<Long> qids = new LinkedHashSet<>();

        for (CompositeAssignmentItem it : items) {
            if (it.getQuestion() != null) {
                // Question-level item → add that one question
                qids.add(it.getQuestion().getQuestionId());
            } else if (it.getSection() != null) {
                // Section-level item → add all questions from that section
                if (it.getSection().getQuestions() != null) {
                    it.getSection().getQuestions().forEach(q -> qids.add(q.getQuestionId()));
                }
            } else if (it.getQuiz() != null) {
                // Quiz-level item → add all questions from all sections
                if (it.getQuiz().getSections() != null) {
                    it.getQuiz().getSections().forEach(sec -> {
                        if (sec.getQuestions() != null) {
                            sec.getQuestions().forEach(q -> qids.add(q.getQuestionId()));
                        }
                    });
                }
            }
        }

        if (qids.isEmpty()) {
            throw new IllegalStateException("Composite has no questions");
        }

        // 5) Load questions in deterministic order derived from qids insertion order
        List<Question> questions = qids.stream()
                .map(id -> questionRepo.findById(id).orElse(null))
                .filter(Objects::nonNull)
                .toList();

        // 6) Compute maxScore (sum of question.marks)
        int maxScore = questions.stream()
                .map(q -> q.getMarks() == null ? 0 : q.getMarks())
                .reduce(0, Integer::sum);

        // 7) Create attempt header
        CandidateCompositeAttempt attempt = new CandidateCompositeAttempt();
        attempt.setCandidate(composite.getCandidate());
        attempt.setComposite(composite);
        attempt.setStatus(AttemptStatus.STARTED);
        attempt.setAttemptNo(taken + 1);
        attempt.setStartedAt(now);
        attempt.setMaxScore(maxScore);
        attempt.setScore(0);
        attempt = attemptRepo.save(attempt);

        // 8) Snapshot exact question list for this attempt
        int order = 1;
        for (Question q : questions) {
            CandidateCompositeQuestionAssignment snap = new CandidateCompositeQuestionAssignment();
            snap.setAttempt(attempt);
            snap.setQuestion(q);
            snap.setOrderNo(order++);
            snapshotRepo.save(snap);
        }

        // 9) Build response (reuse your existing QuestionDTO mapping)
        CompositeAttemptStartResponseDTO res = new CompositeAttemptStartResponseDTO();
        res.setAttemptId(attempt.getAttemptId());
        res.setCompositeAssignmentId(composite.getId());
        res.setQuestions(questions.stream().map(this::toQuestionDTO).toList());
        return res;
    }

    @Override
    public QuizResultDTO submit(Long attemptId, List<AnswerDTO> answers) {
        Instant now = Instant.now();

        // 1) Load attempt and ensure it's STARTED
        CandidateCompositeAttempt attempt = attemptRepo.findById(attemptId)
                .orElseThrow(() -> new IllegalArgumentException("Composite attempt not found: " + attemptId));
        if (attempt.getStatus() != AttemptStatus.STARTED) {
            throw new IllegalStateException("Attempt not open for submission");
        }

        // 2) Load the snapshot to restrict which questions can be answered
        List<CandidateCompositeQuestionAssignment> snapshot = snapshotRepo.findAllByAttempt_AttemptId(attemptId);
        Set<Long> allowed = snapshot.stream()
                .map(s -> s.getQuestion().getQuestionId())
                .collect(Collectors.toSet());

        int total = 0;
        Set<Long> seen = new HashSet<>();

        // 3) Validate and score each answer
        for (AnswerDTO a : answers) {
            Long qid = a.getQuestionId();
            Long oid = a.getSelectedOptionId();

            if (!allowed.contains(qid)) {
                throw new IllegalArgumentException("Answered question not in snapshot: " + qid);
            }
            if (!seen.add(qid)) {
                throw new IllegalArgumentException("Duplicate answer for question: " + qid);
            }

            Question question = questionRepo.findById(qid)
                    .orElseThrow(() -> new IllegalArgumentException("Question not found: " + qid));
            Option option = optionRepo.findById(oid)
                    .orElseThrow(() -> new IllegalArgumentException("Option not found: " + oid));
            if (!option.getQuestion().getQuestionId().equals(qid)) {
                throw new IllegalArgumentException("Option does not belong to question: " + qid);
            }

            boolean correct = option.isCorrect();
            int marks = correct ? (question.getMarks() == null ? 0 : question.getMarks()) : 0;

            // Persist per-answer outcome
            CandidateCompositeAnswer ca = new CandidateCompositeAnswer();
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

    // Your existing mapper: expose only safe fields in the start payload (no isCorrect).
    private QuestionDTO toQuestionDTO(Question q) {
        QuestionDTO dto = new QuestionDTO();
        dto.setQuestionId(q.getQuestionId());
        dto.setQuestionText(q.getQuestionText());
        dto.setDifficultyLevel(q.getDifficultyLevel() != null ? q.getDifficultyLevel().name() : null);
        dto.setMarks(q.getMarks());
        dto.setSectionId(q.getSection() != null ? q.getSection().getSectionId() : null);
        if (q.getOptions() != null) {
            dto.setOptions(q.getOptions().stream().map(o -> {
                OptionDTO od = new OptionDTO();
                od.setOptionId(o.getOptionId());
                od.setLabel(o.getLabel());
                od.setText(o.getText());
                return od;
            }).toList());
        }
        return dto;
    }
}
