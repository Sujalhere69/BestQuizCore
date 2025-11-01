package com.example.bestquizcore.dto;

import com.example.bestquizcore.entity.QuizSection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CandidateDTO {
private Long CandidateId;
private String name;
private DomainDTO domain;
private Set<QuizSectionDTO> assignedSections;
}
