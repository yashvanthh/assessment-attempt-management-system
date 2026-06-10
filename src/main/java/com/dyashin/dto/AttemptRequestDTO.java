package com.dyashin.dto;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AttemptRequestDTO {

    @NotNull(message = "User ID is Required")
    private Long userId;
    @NotNull(message = "Assessment ID is required")
    private Long assessmentId;
}
