package com.example.bestquizcore.service;
import java.util.*;
import com.example.bestquizcore.dto.AssignmentRequestDTO;
import com.example.bestquizcore.dto.AssignmentResponseDTO;
import com.example.bestquizcore.entity.AssignmentStatus;

public interface AssignmentService {
    AssignmentResponseDTO assign(AssignmentRequestDTO req);
    void revoke(Long assignmentId); // optional now
     List<AssignmentResponseDTO> listAssignments(Long candidateId, AssignmentStatus status);
}