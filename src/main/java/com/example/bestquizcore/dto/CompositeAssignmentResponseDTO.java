package com.example.bestquizcore.dto;

import lombok.*;
import java.time.Instant;

@Data
@NoArgsConstructor @AllArgsConstructor @Builder
public class CompositeAssignmentResponseDTO {
    private Long id;
    private Long candidateId;
    private Long domainId;
    private Instant assignedAt;
    private Instant startAt;
    private Instant endAt;
    private Integer maxAttempts;
    private String status;
    private int quizItemCount;
    private int sectionItemCount;
    private int questionItemCount;
}