package com.example.bestquizcore.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

import jakarta.persistence.*;

@Entity
@Table(name="composite_assignments")
@Getter 
@Setter
@NoArgsConstructor 
@AllArgsConstructor
  @Builder
public class CompositeAssignment {
   @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;

   @ManyToOne(optional = false , fetch =FetchType.LAZY)
   @JoinColumn(name="candidate_id")
   private Candidate candidate;

   @ManyToOne(optional = false , fetch = FetchType.LAZY)
   @JoinColumn(name="domain_id")
   private Domain domain;

    @Column(nullable = false, columnDefinition = "DATETIME")
    private Instant assignedAt;

    @Column(columnDefinition = "DATETIME")
    private Instant startAt;

    @Column(columnDefinition = "DATETIME")
    private Instant endAt;

    @Column(nullable = false)
    private int maxAttempts = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignmentStatus status = AssignmentStatus.ASSIGNED;

}
