package com.example.bestquizcore.dto;
import lombok.*;
import java.util.List;
@Data
@NoArgsConstructor 
@AllArgsConstructor

public class CompositeAttemptStartResponseDTO {
    private Long attemptId;
    private Long compositeAssignmentId;
    private List<QuestionDTO> questions; // reuse existing DTOs
}
