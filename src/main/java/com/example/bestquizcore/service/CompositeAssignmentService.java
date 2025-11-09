package com.example.bestquizcore.service;

import com.example.bestquizcore.dto.AssignedQuestionsResponseDTO;
import com.example.bestquizcore.dto.CompositeAssignmentRequestDTO;
import com.example.bestquizcore.dto.CompositeAssignmentResponseDTO;
import com.example.bestquizcore.entity.AssignmentStatus;

import java.util.List;

public interface CompositeAssignmentService {
    CompositeAssignmentResponseDTO assign(Long candidateId, CompositeAssignmentRequestDTO req);

    List<CompositeAssignmentResponseDTO> list(Long candidateId, AssignmentStatus status);
    
    AssignedQuestionsResponseDTO getAssignedQuestions(Long assignmentId);
}