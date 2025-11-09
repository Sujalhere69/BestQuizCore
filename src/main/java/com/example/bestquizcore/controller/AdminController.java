package com.example.bestquizcore.controller;

import com.example.bestquizcore.dto.*;
import com.example.bestquizcore.entity.AssignmentStatus;
import com.example.bestquizcore.service.AdminService;
import com.example.bestquizcore.service.CandidateService;
import com.example.bestquizcore.service.CompositeAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.Pattern;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final CandidateService candidateService;
    private final CompositeAssignmentService compositeAssignmentService;

    // DOMAIN
    @PostMapping("/domains")
    public ResponseEntity<DomainDTO> createDomain(@RequestBody DomainDTO domainDTO) {
        return ResponseEntity.ok(adminService.createDomain(domainDTO));
    }

    @GetMapping("/domains")
    public ResponseEntity<List<DomainDTO>> getAllDomains() {
        return ResponseEntity.ok(adminService.getAllDomains());
    }

    // QUIZ
    @PostMapping("/domains/{domainId}/quizzes")
    public ResponseEntity<QuizDTO> createQuiz(@PathVariable Long domainId, @RequestBody QuizDTO quizDTO) {
        return ResponseEntity.ok(adminService.createQuiz(domainId, quizDTO));
    }

    @GetMapping("/domains/{domainId}/quizzes")
    public ResponseEntity<List<QuizDTO>> getQuizzesByDomain(@PathVariable Long domainId) {
        return ResponseEntity.ok(adminService.getQuizzesByDomainId(domainId));
    }

    // SECTION
    @PostMapping("/quizzes/{quizId}/sections")
    public ResponseEntity<QuizSectionDTO> createSection(@PathVariable Long quizId, @RequestBody QuizSectionDTO sectionDTO) {
        return ResponseEntity.ok(adminService.createSection(quizId, sectionDTO));
    }

    @GetMapping("/quizzes/{quizId}/sections")
    public ResponseEntity<List<QuizSectionDTO>> getSectionsByQuiz(@PathVariable Long quizId) {
        return ResponseEntity.ok(adminService.getSectionsByQuiz(quizId));
    }

    // QUESTION
    @PostMapping("/sections/{sectionId}/questions")
    public ResponseEntity<QuestionDTO> createQuestion(@PathVariable Long sectionId, @RequestBody QuestionDTO questionDTO) {
        return ResponseEntity.ok(adminService.createQuestion(sectionId, questionDTO));
    }

    @GetMapping("/sections/{sectionId}/questions")
    public ResponseEntity<List<QuestionDTO>> getQuestionsBySection(@PathVariable Long sectionId) {
        return ResponseEntity.ok(adminService.getQuestionsBySection(sectionId));
    }

    /**
     * Get all questions by difficulty level
     * @param difficultyLevel The difficulty level to filter by (EASY, MEDIUM, HARD)
     * @return List of questions with the specified difficulty level
     */
    @GetMapping("/questions/difficulty/{difficultyLevel}")
    public ResponseEntity<List<QuestionDTO>> getQuestionsByDifficulty(
            @PathVariable @Pattern(regexp = "(?i)(EASY|MEDIUM|HARD)", message = "Difficulty level must be EASY, MEDIUM, or HARD") String difficultyLevel) {
        return ResponseEntity.ok(adminService.getQuestionsByDifficulty(difficultyLevel));
    }

    /**
     * Get questions by section and difficulty level
     * @param sectionId The ID of the section
     * @param difficultyLevel The difficulty level to filter by (EASY, MEDIUM, HARD)
     * @return List of questions in the section with the specified difficulty level
     */
    @GetMapping("/sections/{sectionId}/questions/difficulty/{difficultyLevel}")
    public ResponseEntity<List<QuestionDTO>> getQuestionsBySectionAndDifficulty(
            @PathVariable Long sectionId,
            @PathVariable @Pattern(regexp = "(?i)(EASY|MEDIUM|HARD)", message = "Difficulty level must be EASY, MEDIUM, or HARD") String difficultyLevel) {
        return ResponseEntity.ok(adminService.getQuestionsBySectionAndDifficulty(sectionId, difficultyLevel));
    }

    /**
     * Get questions by quiz and difficulty level
     * @param quizId The ID of the quiz
     * @param difficultyLevel The difficulty level to filter by (EASY, MEDIUM, HARD)
     * @return List of questions in the quiz with the specified difficulty level
     */
    @GetMapping("/quizzes/{quizId}/questions/difficulty/{difficultyLevel}")
    public ResponseEntity<List<QuestionDTO>> getQuestionsByQuizAndDifficulty(
            @PathVariable Long quizId,
            @PathVariable @Pattern(regexp = "(?i)(EASY|MEDIUM|HARD)", message = "Difficulty level must be EASY, MEDIUM, or HARD") String difficultyLevel) {
        return ResponseEntity.ok(adminService.getQuestionsByQuizAndDifficulty(quizId, difficultyLevel));
    }

    // OPTION
    @PostMapping("/questions/{questionId}/options")
    public ResponseEntity<List<OptionDTO>> createOptionsBatch(@PathVariable Long questionId, @RequestBody List<OptionDTO> optionDTOs) {
        List<OptionDTO> options = adminService.createOptionsBatch(questionId, optionDTOs);
        return ResponseEntity.ok(options);
    }


    @GetMapping("/questions/{questionId}/options")
    public ResponseEntity<List<OptionDTO>> getOptionsByQuestion(@PathVariable Long questionId) {
        return ResponseEntity.ok(adminService.getOptionsByQuestion(questionId));
    }


    // CANDIDATE MANAGEMENT
    @PostMapping("/candidates")
    public ResponseEntity<CandidateDTO> createCandidate(@RequestBody CandidateDTO candidateDTO) {
        return ResponseEntity.ok(candidateService.saveCandidate(candidateDTO));
    }

    // COMPOSITE ASSIGNMENT MANAGEMENT (Admin only)
    @PostMapping("/candidates/{candidateId}/composite-assignments")
    public ResponseEntity<CompositeAssignmentResponseDTO> createCompositeAssignment(
            @PathVariable Long candidateId,
            @RequestBody CompositeAssignmentRequestDTO body
    ) {
        return ResponseEntity.ok(compositeAssignmentService.assign(candidateId, body));
    }
    
    // View all composite assignments for a candidate (Admin view)
    @GetMapping("/candidates/{candidateId}/composite-assignments")
    public ResponseEntity<List<CompositeAssignmentResponseDTO>> listCompositeAssignments(
            @PathVariable Long candidateId,
            @RequestParam(name = "status", required = false) AssignmentStatus status
    ) {
        return ResponseEntity.ok(compositeAssignmentService.list(candidateId, status));
    }

    /**
     * Get all candidates with their domain information
     * @return List of all candidates with their domain details
     */
}
