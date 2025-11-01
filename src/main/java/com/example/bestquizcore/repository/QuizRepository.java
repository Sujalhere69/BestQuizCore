package com.example.bestquizcore.repository;

import com.example.bestquizcore.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findByDomainDomainId(Long domainId);
}

