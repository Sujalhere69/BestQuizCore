package com.example.bestquizcore.repository;

import com.example.bestquizcore.entity.AssignmentStatus;
import com.example.bestquizcore.entity.CompositeAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompositeAssignmentRepository extends JpaRepository<CompositeAssignment, Long> {

    // Get the newest ASSIGNED composite assignment for a candidate in a domain.
    Optional<CompositeAssignment> findTopByCandidate_CandidateIdAndDomain_DomainIdAndStatusOrderByAssignedAtDesc(
            Long candidateId, Long domainId, AssignmentStatus status
    );

    // List all composite assignments for a candidate
    List<CompositeAssignment> findAllByCandidate_CandidateIdOrderByAssignedAtDesc(Long candidateId);

    // List by candidate and status
    List<CompositeAssignment> findAllByCandidate_CandidateIdAndStatusOrderByAssignedAtDesc(Long candidateId, AssignmentStatus status);
}