package com.example.bestquizcore.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "quiz_assignments",
        indexes = {
                @Index(name = "idx_assignment_candidate_quiz", columnList = "candidate_id, quiz_id"),
                @Index(name = "idx_assignment_status_endat", columnList = "status, endAt")
        })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder 
public class QuizAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id")
    private Quiz quiz;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id")
    private Candidate candidate;

    @Column(nullable = false , columnDefinition = "DATETIME")
    private Instant assignedAt;
    @Column(columnDefinition = "DATETIME")
    private Instant startAt;
    // nullable: start of window
    @Column(columnDefinition = "DATETIME")
    private Instant endAt;   // nullable: end of window

    @Column(nullable = false)
    private int maxAttempts = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignmentStatus status = AssignmentStatus.ASSIGNED;
}