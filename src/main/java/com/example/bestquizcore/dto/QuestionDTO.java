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
public class QuestionDTO {
    private Long questionId;
    private String questionText;
    private String difficultyLevel;
    private Integer marks;
    private List<OptionDTO> options;
    private Long sectionId;
}

