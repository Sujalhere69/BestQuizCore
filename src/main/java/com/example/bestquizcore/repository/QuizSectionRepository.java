package com.example.bestquizcore.repository;

import com.example.bestquizcore.entity.QuizSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizSectionRepository extends JpaRepository<QuizSection, Long> {
    List<QuizSection> findByQuizQuizId(Long quizId);
}
