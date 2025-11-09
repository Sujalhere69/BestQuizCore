package com.example.bestquizcore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignedQuestionsResponseDTO {
    private Long assignmentId;
    private Long candidateId;
    private String candidateName;
    private Long domainId;
    private String domainName;
    private List<QuestionDTO> questions;
}
