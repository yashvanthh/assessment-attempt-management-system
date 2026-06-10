package com.dyashin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AttemptResponseDTO {
    private Long userId;
    private Long attemptId;
    private Long assessmentId;
    private String state;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long remainingTime;
    private Integer tabSwitchCount;

    private List<AnswerResponseDTO> answers;

}
