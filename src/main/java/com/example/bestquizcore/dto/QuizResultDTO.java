package com.example.bestquizcore.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class QuizResultDTO {
    private int totalScore;
    private int maxScore;
}
