package com.example.bestquizcore.repository;

import com.example.bestquizcore.entity.Option;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OptionRepository extends JpaRepository<Option, Long> {
    List<Option> findByQuestionQuestionId(Long questionId);
}
