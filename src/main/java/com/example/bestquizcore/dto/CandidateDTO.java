package com.example.bestquizcore.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CandidateDTO {
    @JsonProperty("candidate_id")
    private Long candidateId;
    private String name;
    private DomainDTO domain;
}
