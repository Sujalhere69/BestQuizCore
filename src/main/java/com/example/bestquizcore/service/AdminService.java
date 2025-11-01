package com.example.bestquizcore.service;

import com.example.bestquizcore.dto.*;
import com.example.bestquizcore.entity.*;
import com.example.bestquizcore.mapper.*;
import com.example.bestquizcore.repository.*;
import com.example.bestquizcore.service.CandidateService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final CandidateService candidateService;
    private final DomainRepository domainRepository;
    private final QuizRepository quizRepository;
    private final QuizSectionRepository sectionRepository;
    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final CandidateRepository candidateRepository;
    private final CandidateQuizAttemptRepository candidateQuizAttemptRepository;
    private final CandidateAnswerRepository candidateAnswerRepository;

    private final CandidateMapper candidateMapper;
    private final DomainMapper domainMapper;
    private final QuizMapper quizMapper;
    private final QuizSectionMapper sectionMapper;
    private final QuestionMapper questionMapper;
    private final OptionMapper optionMapper;

    // DOMAIN
    public DomainDTO createDomain(DomainDTO domainDTO) {
        Domain domain = domainMapper.toDomainEntity(domainDTO);
        Domain saved = domainRepository.save(domain);
        return domainMapper.toDomainDTO(saved);
    }

    public List<DomainDTO> getAllDomains() {
        return domainRepository.findAll()
                .stream()
                .map(domainMapper::toDomainDTO)
                .collect(Collectors.toList());
    }

    // QUIZ
    public QuizDTO createQuiz(Long domainId, QuizDTO quizDTO) {
        Domain domain = domainRepository.findById(domainId)
                .orElseThrow(() -> new IllegalArgumentException("Domain not found"));
        Quiz quiz = quizMapper.toQuizEntity(quizDTO);
        quiz.setDomain(domain);
        Quiz saved = quizRepository.save(quiz);
        return quizMapper.toQuizDTO(saved);
    }

    public List<QuizDTO> getQuizzesByDomainId(Long domainId) {
        return quizRepository.findByDomainDomainId(domainId)
                .stream()
                .map(quizMapper::toQuizDTO)
                .collect(Collectors.toList());
    }

    public QuizSectionDTO createSection(Long quizId, QuizSectionDTO sectionDTO) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found"));
        QuizSection section = sectionMapper.toQuizSectionEntity(sectionDTO);
        section.setQuiz(quiz);

        // Convert difficultyLevel string to enum
        if (sectionDTO.getDifficultyLevel() != null) {
            section.setDifficultyLevel(DifficultyLevel.valueOf(sectionDTO.getDifficultyLevel()));
        } else {
            // Set a default if required, or throw an error
            throw new IllegalArgumentException("difficultyLevel cannot be null");
        }

        QuizSection saved = sectionRepository.save(section);
        return sectionMapper.toQuizSectionDTO(saved);
    }


    public List<QuizSectionDTO> getSectionsByQuiz(Long quizId) {
        return sectionRepository.findByQuizQuizId(quizId)
                .stream()
                .map(sectionMapper::toQuizSectionDTO)
                .collect(Collectors.toList());
    }

    // QUESTION
    public QuestionDTO createQuestion(Long sectionId, QuestionDTO questionDTO) {
        QuizSection section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new IllegalArgumentException("Section not found"));
        Question question = questionMapper.toQuestionEntity(questionDTO);
        question.setSection(section);
        if (question.getDifficultyLevel() != null) {
            switch (question.getDifficultyLevel()) {
                case EASY:
                    question.setMarks(1);
                    break;
                case MEDIUM:
                    question.setMarks(2);
                    break;
                case HARD:
                    question.setMarks(3);
                    break;
            }
        }
        Question saved = questionRepository.save(question);
        return questionMapper.toQuestionDTO(saved);
    }

    public List<QuestionDTO> getQuestionsBySection(Long sectionId) {
        return questionRepository.findBySectionSectionId(sectionId)
                .stream()
                .map(questionMapper::toQuestionDTO)
                .collect(Collectors.toList());
    }

    // OPTION
    public List<OptionDTO> createOptionsBatch(Long questionId, List<OptionDTO> optionDTOList) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Question not found"));
       List<Option> options = optionDTOList.stream()
               .map(dto-> {
                 Option option =optionMapper.toOptionEntity(dto);
                 option.setQuestion(question);
                 return option;
               })
               .collect(Collectors.toList());

       List<Option> savedOptions = optionRepository.saveAll(options);

       return  savedOptions.stream()
               .map(optionMapper::toOptionDTO)
               .collect(Collectors.toList());
    }
    public List<OptionDTO> getOptionsByQuestion(Long questionId) {
        return optionRepository.findByQuestionQuestionId(questionId)
                .stream()
                .map(optionMapper::toOptionDTO)
                .collect(Collectors.toList());
    }


    @Transactional
    public QuizResultDTO submitQuiz(QuizSubmissionDTO submission){
        Candidate candidate = candidateRepository.findById(submission.getCandidateId())
                .orElseThrow(()-> new IllegalArgumentException("Candidate Not Found"));

        Quiz quiz=quizRepository.findById(submission.getQuizId())
                .orElseThrow(()-> new IllegalArgumentException("Quiz Not Found"));

        CandidateQuizAttempt attempt = new CandidateQuizAttempt();
        attempt.setCandidate(candidate);
        attempt.setQuiz(quiz);
        CandidateQuizAttempt savedAttempt = candidateQuizAttemptRepository.save(attempt);

        int totalScore =0;
        int maxScore=0;

        for(AnswerDTO answer : submission.getAnswers()){
            Question question = questionRepository.findById(answer.getQuestionId())
                    .orElseThrow(()-> new IllegalArgumentException("Question Not Found"));
            Option selectedOption = optionRepository.findById(answer.getSelectedOptionId())
                    .orElseThrow(()-> new IllegalArgumentException("Option Not Found"));
            maxScore+=question.getMarks();

            boolean isCorrect = selectedOption.isCorrect();
            int marksAwarded =isCorrect? question.getMarks():0;
            totalScore += marksAwarded;

            CandidateAnswer candidateAnswer = new CandidateAnswer();
            candidateAnswer.setAttempt(savedAttempt);
            candidateAnswer.setQuestion(question);
            candidateAnswer.setSelectedOption(selectedOption);
            candidateAnswer.setCorrect(isCorrect);
            candidateAnswer.setMarksAwarded(marksAwarded);
            candidateAnswerRepository.save(candidateAnswer);
        }
        savedAttempt.setScore(totalScore);
        candidateQuizAttemptRepository.save(savedAttempt);

        return  new QuizResultDTO(totalScore,maxScore);

    }

    public void assignQuizToCandidate(Long candidateId , Long quizId){
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(()-> new IllegalArgumentException("Candidate Not Found"));
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(()-> new IllegalArgumentException("Quiz Not Found"));


        CandidateQuizAttempt attempt = new CandidateQuizAttempt();
        attempt.setCandidate(candidate);
        attempt.setQuiz(quiz);
        CandidateQuizAttempt savedAttempt = candidateQuizAttemptRepository.save(attempt);
        candidateQuizAttemptRepository.save(savedAttempt);

        List<QuizSection> sections = quiz.getSections();
        candidate.getAssignedSections().addAll(sections);
        candidateRepository.save(candidate);
    }

    public List<QuestionDTO> getAllQuestionsForCandidate(Long candidateId) {
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(()-> new IllegalArgumentException("Candidate Not Found"));

        //get section id's ssigned to candidate
        Set<Long> assignedSectionIds = candidate.getAssignedSections()
                .stream()
                .map(QuizSection::getSectionId)
                .collect(Collectors.toSet());


        List<Question> questions = questionRepository.findBySectionSectionIdIn(assignedSectionIds);

        //        converting to dto
        return questions.stream()
                .map(questionMapper::toQuestionDTO)
                .collect(Collectors.toList());
    }
}
