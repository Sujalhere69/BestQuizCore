package com.example.bestquizcore.repository;

import com.example.bestquizcore.entity.DifficultyLevel;
import com.example.bestquizcore.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findBySectionSectionIdIn(Collection<Long> sectionIds);
    List<Question> findBySectionSectionId(Long sectionId);
    
    // Find all questions by difficulty level
    List<Question> findByDifficultyLevel(DifficultyLevel difficultyLevel);
    
    // Find questions by section and difficulty level
    List<Question> findBySectionSectionIdAndDifficultyLevel(Long sectionId, DifficultyLevel difficultyLevel);
    
    // Find questions by quiz and difficulty level
    List<Question> findBySectionQuizQuizIdAndDifficultyLevel(Long quizId, DifficultyLevel difficultyLevel);
}
