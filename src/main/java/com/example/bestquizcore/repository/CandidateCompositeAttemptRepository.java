package com.example.bestquizcore.repository;
import java.util.List;
import com.example.bestquizcore.entity.CandidateCompositeAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateCompositeAttemptRepository extends JpaRepository<CandidateCompositeAttempt, Long> {
    List<CandidateCompositeAttempt> findByCandidate_CandidateIdOrderByStartedAtDesc(Long candidateId);

    // Count attempts already taken for the composite assignment (to enforce maxAttempts).
    int countByComposite_Id(Long compositeId);
}