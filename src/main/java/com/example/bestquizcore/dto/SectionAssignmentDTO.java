package com.example.bestquizcore.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
public class SectionAssignmentDTO {
    private Long sectionId;
    private List<Long> questionIds; // IDs of selected questions
}

