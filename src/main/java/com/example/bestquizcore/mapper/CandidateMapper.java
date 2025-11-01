package com.example.bestquizcore.mapper;

import com.example.bestquizcore.dto.*;
import com.example.bestquizcore.entity.*;

import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class CandidateMapper {
    public CandidateDTO toCandidateDTO(Candidate candidate) {
        CandidateDTO dto = new CandidateDTO();
        dto.setCandidateId(candidate.getCandidateId());
        dto.setName(candidate.getName());
        dto.setDomain(toDomainDTO(candidate.getDomain()));

        if(candidate.getAssignedSections() != null) {
            dto.setAssignedSections(candidate.getAssignedSections().stream()
                    .map(this::toQuizSectionDTO)
                    .collect(Collectors.toSet()));
        }
        return dto;
    }
    public DomainDTO toDomainDTO(Domain domain){
        if(domain==null) return null;
        DomainDTO dto = new DomainDTO();
        dto.setDomainId(domain.getDomainId());
        dto.setName(domain.getName());
        return dto;
    }

    public QuizSectionDTO toQuizSectionDTO(QuizSection section){
        if(section==null) return null;
        QuizSectionDTO dto = new QuizSectionDTO();
        dto.setSectionId(section.getSectionId());
        dto.setName(section.getName());
        dto.setDifficultyLevel(section.getDifficultyLevel() != null ? section.getDifficultyLevel().name() : null);
        return dto;
    }
    public QuestionDTO toQuestionDTO(Question question){
        if(question==null) return null;
        QuestionDTO dto = new QuestionDTO();
        dto.setQuestionId(question.getQuestionId());
        dto.setQuestionText(question.getQuestionText());

        if(question.getOptions() != null) {
            dto.setOptions( question.getOptions().stream()
                    .map(this::toOptionDTO)
                    .collect(Collectors.toList()));

        }
        return dto;
    }
    public OptionDTO toOptionDTO(Option option){
        if(option==null) return null;
        OptionDTO dto = new OptionDTO();
        dto.setOptionId(option.getOptionId());
        dto.setLabel(option.getLabel());
        dto.setCorrect(option.isCorrect());
        dto.setText(option.getText());
        return dto;
    }

    public Candidate toCandidateEntity(CandidateDTO candidateDTO) {
        if (candidateDTO == null) {
            return null;
        }
        Candidate candidate = new Candidate();
        candidate.setCandidateId(candidateDTO.getCandidateId());
        candidate.setName(candidateDTO.getName());

        candidate.setDomain(toDomainEntity(candidateDTO.getDomain()));

        if (candidateDTO.getAssignedSections() != null) {
            Set<QuizSection> sections = candidateDTO.getAssignedSections().stream()
                    .map(this::toQuizSectionEntity)
                    .collect(Collectors.toSet());
            candidate.setAssignedSections(sections);
        }
        return candidate;
    }

    private Domain toDomainEntity(DomainDTO domainDTO) {
        if (domainDTO == null) return null;
        Domain domain = new Domain();
        domain.setDomainId(domainDTO.getDomainId());
        domain.setName(domainDTO.getName());
        return domain;
    }

    private QuizSection toQuizSectionEntity(QuizSectionDTO dto) {
        if (dto == null) return null;
        QuizSection section = new QuizSection();
        section.setSectionId(dto.getSectionId());
        section.setName(dto.getName());
        // optionally convert difficultyLevel string to enum if needed
        return section;
    }
}
