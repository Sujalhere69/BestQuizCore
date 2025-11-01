package com.example.bestquizcore.service;

import com.example.bestquizcore.dto.CandidateDTO;
import com.example.bestquizcore.entity.Candidate;
import com.example.bestquizcore.entity.QuizSection;
import com.example.bestquizcore.mapper.CandidateMapper;
import com.example.bestquizcore.repository.CandidateRepository;
import com.example.bestquizcore.repository.QuizSectionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CandidateService {

    private final CandidateRepository candidateRepository;
    private final QuizSectionRepository sectionRepository;
    private final CandidateMapper candidateMapper;

    @Transactional
    public Candidate assignSectionToCandidate(Long candidateId, Long sectionId) {
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new IllegalArgumentException("Candidate not found"));
        QuizSection section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new IllegalArgumentException("Section not found"));

        candidate.getAssignedSections().add(section);
        return candidateRepository.save(candidate);
    }

        public CandidateDTO saveCandidate(CandidateDTO candidateDTO) {
            Candidate candidate = candidateMapper.toCandidateEntity(candidateDTO);
            Candidate saved = candidateRepository.save(candidate);
            return candidateMapper.toCandidateDTO(saved);
        }


    public CandidateDTO getCandidateDtoById(Long candidateId) {
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new IllegalArgumentException("Candidate not found"));
        return candidateMapper.toCandidateDTO(candidate);
    }
}
