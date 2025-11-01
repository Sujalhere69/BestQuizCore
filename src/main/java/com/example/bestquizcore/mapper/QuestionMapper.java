package com.example.bestquizcore.mapper;

import com.example.bestquizcore.dto.QuestionDTO;
import com.example.bestquizcore.entity.DifficultyLevel;
import com.example.bestquizcore.entity.Question;
import org.springframework.stereotype.Component;

@Component
public class QuestionMapper {
    public QuestionDTO toQuestionDTO(Question question) {
        if (question == null) return null;
        QuestionDTO dto = new QuestionDTO();
        dto.setQuestionId(question.getQuestionId());
        dto.setQuestionText(question.getQuestionText());
        if(question.getDifficultyLevel()!=null){
            dto.setDifficultyLevel(question.getDifficultyLevel().name());
        }
        dto.setMarks(question.getMarks());
        // You can add options mapping here if needed
        return dto;
    }

    public Question toQuestionEntity(QuestionDTO dto) {
        if (dto == null) return null;
        Question question = new Question();
        question.setQuestionId(dto.getQuestionId());
        question.setQuestionText(dto.getQuestionText());
        if(dto.getDifficultyLevel()!=null){
            question.setDifficultyLevel(DifficultyLevel.valueOf(dto.getDifficultyLevel()));
        }
        return question;
    }
}
