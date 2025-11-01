package com.example.bestquizcore.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class CandidateAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long answerId;

    @ManyToOne
    private CandidateQuizAttempt attempt;

    @ManyToOne
    private Question question;

    @ManyToOne
    private Option selectedOption;

    private boolean correct;

    private int marksAwarded;
}
