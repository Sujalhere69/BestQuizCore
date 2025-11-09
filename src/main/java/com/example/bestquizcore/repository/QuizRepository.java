package com.example.bestquizcore.repository;

import com.example.bestquizcore.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findByDomainDomainId(Long domainId);
     @Query("SELECT q FROM Quiz q LEFT JOIN FETCH q.sections s LEFT JOIN FETCH s.questions qu LEFT JOIN FETCH qu.options WHERE q.quizId = :id")
     Optional<Quiz> findByIdWithSectionsAndQuestions(@Param("id") Long id);
}

