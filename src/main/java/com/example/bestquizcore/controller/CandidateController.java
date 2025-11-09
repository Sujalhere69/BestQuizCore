package com.example.bestquizcore.controller;

import com.example.bestquizcore.dto.*;
import com.example.bestquizcore.entity.AssignmentStatus;
import com.example.bestquizcore.service.CompositeAssignmentService;
import com.example.bestquizcore.service.CompositeAttemptService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidate")
@RequiredArgsConstructor
public class CandidateController {
    private final CompositeAssignmentService compositeAssignmentService;
    private final CompositeAttemptService compositeAttemptService;

    // View available assignments
    @GetMapping("/{candidateId}/assignments")
    public ResponseEntity<List<CompositeAssignmentResponseDTO>> getAssignments(
            @PathVariable Long candidateId,
            @RequestParam(name = "status", required = false) AssignmentStatus status) {
        return ResponseEntity.ok(compositeAssignmentService.list(candidateId, status));
    }

    // Start an attempt
    @PostMapping("/attempts/start")
    public ResponseEntity<CompositeAttemptStartResponseDTO> startAttempt(
            @RequestBody CompositeAttemptStartRequestDTO request) {
        return ResponseEntity.ok(compositeAttemptService.start(request));
    }

    // Submit an attempt
    @PostMapping("/attempts/submit")
    public ResponseEntity<QuizResultDTO> submitAttempt(
            @RequestBody SubmitAttemptRequest request) {
        return ResponseEntity.ok(
            compositeAttemptService.submit(request.getAttemptId(), request.getAnswers())
        );
    }

    // View attempt history
    @GetMapping("/{candidateId}/attempts")
    public ResponseEntity<List<AttemptHistoryDTO>> getAttemptHistory(
            @PathVariable Long candidateId) {
        return ResponseEntity.ok(compositeAttemptService.getAttemptHistory(candidateId));
    }

    // DTO for request body
    @Data
    public static class SubmitAttemptRequest {
        private Long attemptId;
        private List<AnswerDTO> answers;
    }
}