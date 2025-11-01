package com.example.bestquizcore.repository;

import com.example.bestquizcore.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findBySectionSectionIdIn(Collection<Long> sectionIds);
    List<Question> findBySectionSectionId(Long sectionId);

}
