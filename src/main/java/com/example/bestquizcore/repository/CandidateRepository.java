package com.example.bestquizcore.repository;

import com.example.bestquizcore.entity.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {
    @Query("SELECT c FROM Candidate c LEFT JOIN FETCH c.domain WHERE c.id = :candidateId")
    Optional<Candidate> findByIdWithDomain(@Param("candidateId") Long candidateId);

    @Query("SELECT c FROM Candidate c LEFT JOIN FETCH c.domain")
    Collection<Candidate> findAllWithDomain();
}