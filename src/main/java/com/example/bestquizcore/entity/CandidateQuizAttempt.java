package com.example.bestquizcore.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
public class CandidateQuizAttempt {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long attemptId;

    @ManyToOne
    private Candidate candidate;

   @ManyToOne
    private Quiz quiz;

   private int score;




}
