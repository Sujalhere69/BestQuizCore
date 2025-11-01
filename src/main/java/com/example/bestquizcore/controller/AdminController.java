package com.example.bestquizcore.controller;

import com.example.bestquizcore.dto.*;
import com.example.bestquizcore.service.AdminService;
import com.example.bestquizcore.service.CandidateQuestionAssignmentService;
import com.example.bestquizcore.service.CandidateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final CandidateService candidateService;
    private final CandidateQuestionAssignmentService candidateQuestionAssignmentService;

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

    // CANDIDATE SECTION ASSIGNMENT
    @PostMapping("/candidates/{candidateId}/assignSection/{sectionId}")
    public ResponseEntity<Void> assignSectionToCandidate(
            @PathVariable Long candidateId,
            @PathVariable Long sectionId) {
        candidateService.assignSectionToCandidate(candidateId, sectionId);
        return ResponseEntity.ok().build();
    }

    // CANDIDATE
    @PostMapping("/candidates")
    public ResponseEntity<CandidateDTO> createCandidate(@RequestBody CandidateDTO candidateDTO) {
        return ResponseEntity.ok(candidateService.saveCandidate(candidateDTO));
    }

    @GetMapping("/candidates/{id}")
    public ResponseEntity<CandidateDTO> getCandidate(@PathVariable Long id) {
        return ResponseEntity.ok(candidateService.getCandidateDtoById(id));
    }


//    @PostMapping("/candidates/{candidateId}/assign-section")
//    public ResponseEntity<Void> assignQuestionsToCandidate(
//            @PathVariable Long candidateId,
//            @RequestBody SectionAssignmentDTO assignmentDTO) {
//        candidateQuestionAssignmentService.assignSpecificQuestionsToCandidate(
//                candidateId,
//                assignmentDTO.getSectionId(),
//                assignmentDTO.getQuestionIds());
//        return ResponseEntity.ok().build();
//    }

    @PostMapping("/candidate/{candidateId}/quizzes/{quizId}/assign")
    public ResponseEntity<String> assignQuizToCandidate(
            @PathVariable Long candidateId,
            @PathVariable Long quizId
    ){
        adminService.assignQuizToCandidate(candidateId , quizId);
        return ResponseEntity.ok("Quiz Assigned Successfully");
    }

    @GetMapping("/candidates/{candidateId}/assigned-questions")
    public ResponseEntity<List<QuestionDTO>> getAssignedQuestions(@PathVariable Long candidateId){
     List<QuestionDTO> assignedQuestions = adminService.getAllQuestionsForCandidate(candidateId);
     return  ResponseEntity.ok(assignedQuestions);
    }

    @PostMapping("/quizzes/submit")
    public ResponseEntity<QuizResultDTO> submitQuizAnswers(@RequestBody QuizSubmissionDTO submissionDTO) {
        QuizResultDTO result = adminService.submitQuiz(submissionDTO);
        return ResponseEntity.ok(result);
    }
}
