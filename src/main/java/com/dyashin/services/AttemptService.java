package com.dyashin.services;

import com.dyashin.dto.AttemptRequestDTO;
import com.dyashin.dto.AttemptResponseDTO;


public interface AttemptService {
    AttemptResponseDTO startAttempt(AttemptRequestDTO dto);
    AttemptResponseDTO getActiveAttempt(Long userId);
    AttemptResponseDTO getAttemptById(Long attemptId);
    void autoSubmit(Long attemptId);
    void submitAttempt(Long attemptId);
    String incrementTabSwitch(Long attemptId);
    Long getRemainingTime(Long attemptId);

    void resumeAttempt(Long attemptId);

    void pauseAttempt(Long attemptId);
}
