package com.example.bestquizcore.service;

import com.example.bestquizcore.dto.CandidateDTO;
import com.example.bestquizcore.entity.Candidate;
import com.example.bestquizcore.entity.Domain;
import com.example.bestquizcore.entity.QuizSection;
import com.example.bestquizcore.mapper.CandidateMapper;
import com.example.bestquizcore.repository.CandidateRepository;
import com.example.bestquizcore.repository.DomainRepository;
import com.example.bestquizcore.repository.QuizSectionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CandidateService {

    private final CandidateRepository candidateRepository;
    private final QuizSectionRepository sectionRepository;
    private final DomainRepository domainRepository;
    private final CandidateMapper candidateMapper;

    @Transactional
    public Candidate assignSectionToCandidate(Long candidateId, Long sectionId) {
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new IllegalArgumentException("Candidate not found"));
        QuizSection section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new IllegalArgumentException("Section not found"));
        return candidateRepository.save(candidate);
    }

        @Transactional
    public CandidateDTO saveCandidate(CandidateDTO candidateDTO) {
        if (candidateDTO == null) {
            throw new IllegalArgumentException("Candidate DTO cannot be null");
        }
        
        // Create new candidate
        Candidate candidate = new Candidate();
        candidate.setName(candidateDTO.getName());
        
        // Set domain if provided
        if (candidateDTO.getDomain() != null && candidateDTO.getDomain().getDomainId() != null) {
            // Fetch the domain to ensure we have all its properties
            Domain domain = domainRepository.findById(candidateDTO.getDomain().getDomainId())
                .orElseThrow(() -> new IllegalArgumentException("Domain not found"));
            candidate.setDomain(domain);
        } else {
            throw new IllegalArgumentException("Domain is required");
        }
        
        // Save the candidate
        Candidate saved = candidateRepository.save(candidate);
        
        // Fetch the saved candidate with domain initialized
        Optional<Candidate> withDomain = candidateRepository.findByIdWithDomain(saved.getCandidateId());
        if (withDomain.isEmpty()) {
            throw new IllegalStateException("Failed to load candidate with domain");
        }
            
        // Return the saved candidate as DTO
        return candidateMapper.toCandidateDTO(withDomain.get());
    }


    public CandidateDTO getCandidateDtoById(Long candidateId) {
        Optional<Candidate> candidate = candidateRepository.findByIdWithDomain(candidateId);
        if (candidate.isEmpty()) {
            throw new IllegalArgumentException("Candidate not found");
        }
        return candidateMapper.toCandidateDTO(candidate.get());
    }

//    public List<CandidateDTO> getAllCandidates() {
//        return candidateRepository.findAllWithDomain().stream()
//                .map(candidateMapper::toCandidateDTO)
//                .collect(Collectors.toList());
//    }
}
