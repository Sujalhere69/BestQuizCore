package com.example.bestquizcore.controller;

import com.example.bestquizcore.dto.AssignedQuestionsResponseDTO;
import com.example.bestquizcore.service.CompositeAssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assignments")
@Tag(name = "Assignment Management", description = "APIs for managing assignments and retrieving assigned questions")
public class AssignmentController {

    private final CompositeAssignmentService assignmentService;

    public AssignmentController(CompositeAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping("/{assignmentId}/questions")
    @Operation(summary = "Get all questions assigned in a specific assignment")
    public ResponseEntity<AssignedQuestionsResponseDTO> getAssignedQuestions(
            @PathVariable Long assignmentId) {
        
        AssignedQuestionsResponseDTO response = assignmentService.getAssignedQuestions(assignmentId);
        return ResponseEntity.ok(response);
    }
}
