package com.example.bestquizcore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor @AllArgsConstructor @Builder
public class CompositeAssignmentRequestDTO {
    private Long domainId;
    private Instant startAt;
    private Instant endAt;
    private Integer maxAttempts;
    private List<CompositeAssignItemDTO> items; // optional
}