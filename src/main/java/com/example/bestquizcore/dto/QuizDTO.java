package com.example.bestquizcore.dto;

import lombok.*;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuizDTO {
    private Long quizId;
    private String title;
    private String description; // Optional, add if you have description field in Quiz entity
    private DomainDTO domain; // Domain info for which this quiz belongs
    private Set<QuizSectionDTO> sections; // The sections inside this quiz
}
