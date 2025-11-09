package com.example.bestquizcore.mapper;

import com.example.bestquizcore.dto.QuizDTO;
import com.example.bestquizcore.dto.QuizDetailDTO;
import com.example.bestquizcore.dto.SectionDetailDTO;
import com.example.bestquizcore.entity.Quiz;

import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

@Component
public class QuizMapper {
    public QuizDTO toQuizDTO(Quiz quiz) {
        if (quiz == null) return null;
        QuizDTO dto = new QuizDTO();
        dto.setQuizId(quiz.getQuizId());
        dto.setTitle(quiz.getTitle());
        // Add more fields as needed
        return dto;
    }

    public Quiz toQuizEntity(QuizDTO dto) {
        if (dto == null) return null;
        Quiz quiz = new Quiz();
        quiz.setQuizId(dto.getQuizId());
        quiz.setTitle(dto.getTitle());
        return quiz;
    }

}

