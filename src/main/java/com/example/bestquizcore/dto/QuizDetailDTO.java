package com.example.bestquizcore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizDetailDTO {
    private Long quizId;
    private String title;
    private String description;
    private Long domainId;
    private List<SectionDetailDTO> sections;
}
