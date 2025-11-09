package com.example.bestquizcore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

import com.example.bestquizcore.entity.AssignmentStatus;
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class AssignmentResponseDTO {
    // DB id of the assignment
    private Long id;

    private Long candidateId;
    private Long quizId;

    // When the assignment was created
    private Instant assignedAt;

    // Time window (may be nulls)
    private Instant startAt;
    private Instant endAt;

    // Allowed attempts
    private int maxAttempts;

    // ASSIGNED | REVOKED | EXPIRED (string for API readability)
    private AssignmentStatus status;
}