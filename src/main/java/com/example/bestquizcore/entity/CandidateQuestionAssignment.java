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

    // You can add fields like answer, score, timeTaken if needed later
}
