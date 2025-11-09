package com.example.bestquizcore.service;

import com.example.bestquizcore.dto.AttemptHistoryDTO;
import com.example.bestquizcore.dto.CompositeAttemptStartRequestDTO;
import com.example.bestquizcore.dto.CompositeAttemptStartResponseDTO;
import com.example.bestquizcore.dto.AnswerDTO;
import com.example.bestquizcore.dto.QuizResultDTO;

import java.util.List;

public interface CompositeAttemptService {
    CompositeAttemptStartResponseDTO start(CompositeAttemptStartRequestDTO req);
    QuizResultDTO submit(Long attemptId, List<AnswerDTO> answers);
    List<AttemptHistoryDTO> getAttemptHistory(Long candidateId);

}