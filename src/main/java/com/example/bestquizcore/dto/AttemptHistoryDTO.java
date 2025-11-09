package com.example.bestquizcore.dto;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttemptHistoryDTO {
    private Long attemptId;
    private Instant startedAt;
    private Instant completedAt;
    private Double score;
    private String status;  // e.g., "COMPLETED", "IN_PROGRESS"
}
