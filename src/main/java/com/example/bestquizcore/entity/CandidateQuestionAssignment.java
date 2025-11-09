package com.example.bestquizcore.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class CandidateQuestionAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Candidate candidate;

    @ManyToOne
    private QuizSection section;

    @ManyToOne
    private Question question;

    // in CandidateQuestionAssignment.java
    @ManyToOne
    @JoinColumn(name = "attempt_id")
    private CandidateQuizAttempt attempt;

    @Column(name = "order_no")
    private Integer orderNo;

    // You can add fields like answer, score, timeTaken if needed later
}
