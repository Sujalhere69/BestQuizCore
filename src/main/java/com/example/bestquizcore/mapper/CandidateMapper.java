package com.example.bestquizcore.mapper;

import com.example.bestquizcore.dto.*;
import com.example.bestquizcore.entity.*;
import org.springframework.stereotype.Component;
import java.util.stream.Collectors;

@Component
public class CandidateMapper {
    public CandidateDTO toCandidateDTO(Candidate candidate) {
        if (candidate == null) {
            return null;
        }
        return CandidateDTO.builder()
                .candidateId(candidate.getCandidateId())
                .name(candidate.getName())
                .domain(toDomainDTO(candidate.getDomain()))
                .build();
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
//        dto.setCorrect(option.isCorrect());
        dto.setText(option.getText());
        return dto;
    }

    public Candidate toCandidateEntity(CandidateDTO candidateDTO) {
        if (candidateDTO == null) {
            return null;
        }
        return Candidate.builder()
                .candidateId(candidateDTO.getCandidateId())
                .name(candidateDTO.getName())
                .domain(toDomainEntity(candidateDTO.getDomain()))
                .build();
    }

    private Domain toDomainEntity(DomainDTO domainDTO) {
        if (domainDTO == null) return null;
        Domain domain = new Domain();
        domain.setDomainId(domainDTO.getDomainId());
        domain.setName(domainDTO.getName());
        return domain;
    }

}
