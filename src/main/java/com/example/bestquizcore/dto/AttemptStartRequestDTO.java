package com.example.bestquizcore.dto;

import lombok.Data;

@Data
public class AttemptStartRequestDTO {
    private Long candidateId;
    private Long quizId;
}

