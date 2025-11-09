package com.example.bestquizcore.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "composite_assignment_items",
       uniqueConstraints = {
         @UniqueConstraint(name="uq_comp_item_quiz", columnNames={"composite_id","quiz_id"}),
         @UniqueConstraint(name="uq_comp_item_section", columnNames={"composite_id","section_id"}),
         @UniqueConstraint(name="uq_comp_item_question", columnNames={"composite_id","question_id"})
       })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CompositeAssignmentItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "composite_id")
    private CompositeAssignment composite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id")
    private Quiz quiz; // exactly one of quiz/section/question must be non-null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id")
    private QuizSection section;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id")
    private Question question;
}