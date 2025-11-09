package com.example.bestquizcore.dto;

import lombok.Data;
import java.util.List;

@Data
public class AttemptStartResponseDTO {
    private Long attemptId;
    private Long quizId;

    // Use your existing QuestionDTO, but ensure it does NOT expose 'isCorrect'
    private List<QuestionDTO> questions;
}