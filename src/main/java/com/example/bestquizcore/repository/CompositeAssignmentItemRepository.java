package com.example.bestquizcore.repository;

import com.example.bestquizcore.entity.CompositeAssignmentItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompositeAssignmentItemRepository extends JpaRepository<CompositeAssignmentItem, Long> {

    // Load all items (quiz/section/question picks) for a composite assignment.
    List<CompositeAssignmentItem> findAllByComposite_Id(Long compositeId);
    
    // Delete all items for a composite assignment
    void deleteAllByComposite_Id(Long compositeId);
}