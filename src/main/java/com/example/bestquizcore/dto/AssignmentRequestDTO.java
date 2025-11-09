package com.example.bestquizcore.dto;

import lombok.Data;

import java.time.Instant;
@Data
public class AssignmentRequestDTO {

    private Long candidateId;

    private Long quizId;

    private Instant startAt;
    private Instant endAt;
    private Integer maxAttempts;
}
