package com.example.bestquizcore.service;

import com.example.bestquizcore.dto.*;
import java.util.List;

public interface AttemptService {
    AttemptStartResponseDTO startAttempt(AttemptStartRequestDTO req);
    QuizResultDTO submit(Long attemptId, List<AnswerDTO> answers);
}