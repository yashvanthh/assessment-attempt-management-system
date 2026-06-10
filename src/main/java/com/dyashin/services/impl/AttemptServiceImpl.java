package com.dyashin.services.impl;

import com.dyashin.dto.AnswerResponseDTO;
import com.dyashin.dto.AttemptRequestDTO;
import com.dyashin.dto.AttemptResponseDTO;
import com.dyashin.entity.Answer;
import com.dyashin.entity.Attempt;
import com.dyashin.exception.InvalidStateException;
import com.dyashin.exception.ResourceNotFoundException;
import com.dyashin.modals.AttemptState;
import com.dyashin.repository.AnswerRepository;
import com.dyashin.repository.AttemptRepository;
import com.dyashin.services.AttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@Service
public class AttemptServiceImpl implements AttemptService {
    private final AttemptRepository attemptRepo;
    private final AnswerRepository answerRepo;

    @Override
    public AttemptResponseDTO startAttempt(AttemptRequestDTO dto) {
        if (attemptRepo.existsByUserIdAndIsActiveTrue(dto.getUserId())) {
            throw new InvalidStateException("User already has an active attempt");
        }
        LocalDateTime now = LocalDateTime.now();
        Attempt attempt = mapToEntity(dto);
        Attempt saved = attemptRepo.save(attempt);
        return mapToResponse(saved);
    }

    @Override
    public AttemptResponseDTO getActiveAttempt(Long userId) {
        Attempt attempt = attemptRepo.findByUserIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No active attempt found"));
        return mapToResponse(attempt);
    }

    @Override
    public AttemptResponseDTO getAttemptById(Long attemptId) {
        Attempt attempt=getAttemptOrThrow(attemptId);
        return mapToResponse(attempt);
    }

    @Override
    public void autoSubmit(Long attemptId) {
        Attempt attempt = getAttemptOrThrow(attemptId);
        if (attempt.getAttemptState() != AttemptState.IN_PROGRESS) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        attempt.setEndTime(now);
        long duration = Duration.between(attempt.getStartTime(), now).getSeconds();
        attempt.setDurationSeconds(duration);
        attempt.setAttemptState(AttemptState.AUTO_SUBMITTED);
        attempt.setIsActive(false);
        attemptRepo.save(attempt);
    }

    @Override
    public void submitAttempt(Long attemptId) {
        Attempt attempt = getAttemptOrThrow(attemptId);
        if (attempt.getAttemptState() != AttemptState.IN_PROGRESS) {
            throw new InvalidStateException("Only active attempts can be submitted");
        }
        LocalDateTime now = LocalDateTime.now();
        attempt.setEndTime(now);
        long duration = Duration.between(attempt.getStartTime(), now).getSeconds();
        attempt.setDurationSeconds(duration);
        attempt.setAttemptState(AttemptState.SUBMITTED);
        attempt.setIsActive(false);
        attemptRepo.save(attempt);
    }
    @Override
    public String incrementTabSwitch(Long attemptId) {
        Attempt attempt = getAttemptOrThrow(attemptId);
        if (!attempt.getIsActive()) {
            return "Attempt already completed";
        }
        int count = attempt.getTabSwitchCount() + 1;
        attempt.setTabSwitchCount(count);
        if (count == 1) {
            attempt.setAttemptState(AttemptState.PAUSED);
            attempt.setIsActive(false);

            attemptRepo.save(attempt);

            return "Attempt paused due to tab switch";
        }
        if (count >= 2) {
            autoSubmit(attemptId);
            return "Auto submitted due to tab switching";
        }
        attemptRepo.save(attempt);
        return "Tab switch recorded";
    }
    @Override
    public Long getRemainingTime(Long attemptId) {

        Attempt attempt = getAttemptOrThrow(attemptId);

        if (attempt.getAttemptState() == AttemptState.PAUSED) {
            return attempt.getRemainingTimeSeconds();
        }

        long remaining = Duration.between(
                LocalDateTime.now(),
                attempt.getEndTime()
        ).getSeconds();

        return Math.max(remaining, 0);
    }
    @Override
    public void resumeAttempt(Long attemptId) {

        Attempt attempt = getAttemptOrThrow(attemptId);

        if (attempt.getAttemptState() != AttemptState.PAUSED) {
            throw new InvalidStateException(
                    "Only paused attempts can be resumed"
            );
        }

        attempt.setEndTime(
                LocalDateTime.now()
                        .plusSeconds(
                                attempt.getRemainingTimeSeconds()
                        )
        );

        attempt.setPausedAt(null);

        attempt.setAttemptState(
                AttemptState.IN_PROGRESS
        );

        attempt.setIsActive(true);

        attemptRepo.save(attempt);
    }

    @Override
    public void pauseAttempt(Long attemptId) {

        Attempt attempt = getAttemptOrThrow(attemptId);

        if (attempt.getAttemptState() != AttemptState.IN_PROGRESS) {
            throw new InvalidStateException(
                    "Only active attempts can be paused"
            );
        }

        long remaining = Duration.between(
                LocalDateTime.now(),
                attempt.getEndTime()
        ).getSeconds();

        attempt.setRemainingTimeSeconds(
                Math.max(remaining, 0)
        );

        attempt.setPausedAt(
                LocalDateTime.now()
        );

        attempt.setAttemptState(
                AttemptState.PAUSED
        );

        attempt.setIsActive(false);

        attemptRepo.save(attempt);
    }

//private methods
    private Attempt getAttemptOrThrow(Long attemptId){
        return attemptRepo.findById(attemptId)
                .orElseThrow(()->new ResourceNotFoundException("Attempt not found"));
    }

    //Mapping methods
    private Attempt mapToEntity(AttemptRequestDTO dto) {
        LocalDateTime now = LocalDateTime.now();
        return Attempt.builder()
                .userId(dto.getUserId())
                .assessmentId(dto.getAssessmentId())
                .startTime(now)
                .attemptState(AttemptState.IN_PROGRESS)
                .durationSeconds(1800L)
                .remainingTimeSeconds(1800L)
                .endTime(now.plusSeconds(1800))
                .isActive(true)
                .tabSwitchCount(0)
                .build();}

    private AttemptResponseDTO mapToResponse(Attempt attempt) {
        long remainingTime = Duration.between(LocalDateTime.now(), attempt.getEndTime()).getSeconds();

        List<Answer> answers=answerRepo.findAllByAttemptId(attempt.getId());
        List<AnswerResponseDTO> answerDTOs=answers.stream()
                .map(a->AnswerResponseDTO.builder()
                        .questionId(a.getQuestionId())
                        .response(a.getResponse())
                        .build()

                ).toList();
        return AttemptResponseDTO.builder()
                .userId(attempt.getUserId())
                .attemptId(attempt.getId())
                .assessmentId(attempt.getAssessmentId())
                //
                .state(attempt.getAttemptState().name())
                //
                .startTime(attempt.getStartTime())
                .endTime(attempt.getEndTime())
                .remainingTime(Math.max(remainingTime, 0))
                .tabSwitchCount(attempt.getTabSwitchCount())
                .answers(answerDTOs)
                .build();

    }



}
