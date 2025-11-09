package com.example.bestquizcore.dto;

import jakarta.persistence.Entity;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Setter
@Data
public class QuizSubmissionDTO {
    private Long attemptId;
    private Long candidateId;
    private Long quizId;
    private List<AnswerDTO> answers;
}
