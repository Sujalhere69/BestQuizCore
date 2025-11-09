package com.example.bestquizcore.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "candidate_composite_answer")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CandidateCompositeAnswer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private CandidateCompositeAttempt attempt;

    @ManyToOne(optional = false)
    private Question question;

    @ManyToOne(optional = false)
    @JoinColumn(name = "selected_option_id")
    private Option selectedOption;

    @Column(nullable = false)
    private boolean isCorrect;

    @Column(nullable = false)
    private int marksAwarded;
}