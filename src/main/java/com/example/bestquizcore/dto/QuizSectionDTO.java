package com.example.bestquizcore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QuizSectionDTO {
    private Long sectionId;
    private String name;
    private String difficultyLevel;
    private List<QuestionDTO> questions;
}

