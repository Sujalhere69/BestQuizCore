package com.example.bestquizcore.mapper;

import com.example.bestquizcore.dto.QuizSectionDTO;
import com.example.bestquizcore.entity.QuizSection;
import org.springframework.stereotype.Component;

@Component
public class QuizSectionMapper {
    public QuizSectionDTO toQuizSectionDTO(QuizSection section) {
        if (section == null) return null;
        QuizSectionDTO dto = new QuizSectionDTO();
        dto.setSectionId(section.getSectionId());
        dto.setName(section.getName());
        dto.setDifficultyLevel(section.getDifficultyLevel() != null ? section.getDifficultyLevel().name() : null);
        return dto;
    }

    public QuizSection toQuizSectionEntity(QuizSectionDTO dto) {
        if (dto == null) return null;
        QuizSection section = new QuizSection();
        section.setSectionId(dto.getSectionId());
        section.setName(dto.getName());
        // map difficulty level if needed
        return section;
    }
}
