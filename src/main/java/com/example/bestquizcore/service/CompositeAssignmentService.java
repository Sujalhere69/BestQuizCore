package com.example.bestquizcore.service;

import com.example.bestquizcore.dto.*;
import com.example.bestquizcore.entity.AssignmentStatus;

import java.util.List;

public interface CompositeAssignmentService {
    CompositeAssignmentResponseDTO assign(Long candidateId, CompositeAssignmentRequestDTO req);
    
    BulkAssignmentResponseDTO bulkAssign(BulkAssignmentRequestDTO bulkRequest);

    List<CompositeAssignmentResponseDTO> list(Long candidateId, AssignmentStatus status);
    
    AssignedQuestionsResponseDTO getAssignedQuestions(Long assignmentId);
    
    void deleteAssignment(Long assignmentId);
}