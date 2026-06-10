package com.dyashin.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AnswerRequestDTO {
    @NotNull(message = "Attempt ID is required")
    private Long attemptId;
    @NotNull(message = "Question ID is required")
    private Long questionId;
    @NotBlank(message = "Answer cannot be empty")
    private String response;
}
