package com.example.bestquizcore.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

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
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AttemptStatus status;

    @Column(nullable = false)
    private int attemptNo;

    @Column(nullable = false, columnDefinition = "DATETIME")
    private Instant startedAt;
    @Column(columnDefinition = "DATETIME")
    private Instant submittedAt;

    @Column(nullable = false)
    private int maxScore;

    @ManyToOne
    @JoinColumn(name = "assignment_id")
    private QuizAssignment assignment;




}
