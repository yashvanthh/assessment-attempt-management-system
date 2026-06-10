package com.dyashin.entity;


import com.dyashin.modals.AttemptState;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Attempt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long assessmentId;

    @Enumerated(EnumType.STRING)
    private AttemptState attemptState;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    private Long durationSeconds;

    private Boolean isActive;

    private Integer tabSwitchCount=0;
    private Long remainingTimeSeconds;

    private LocalDateTime pausedAt;



}
