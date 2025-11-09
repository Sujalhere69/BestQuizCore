package com.example.bestquizcore.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "candidate_composite_attempt")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CandidateCompositeAttempt {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long attemptId;

    @ManyToOne(optional = false)
    private Candidate candidate;

    @ManyToOne(optional = false)
    @JoinColumn(name = "composite_id")
    private CompositeAssignment composite;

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

    @Column(nullable = false)
    private int score;
}