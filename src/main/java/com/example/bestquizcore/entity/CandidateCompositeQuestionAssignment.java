package com.example.bestquizcore.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "candidate_composite_question_assignment")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CandidateCompositeQuestionAssignment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "attempt_id")
    private CandidateCompositeAttempt attempt;

    @ManyToOne(optional = false)
    private Question question;

    @Column(nullable = false)
    private int orderNo;
}