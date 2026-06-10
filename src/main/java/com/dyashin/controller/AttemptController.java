package com.dyashin.controller;

import com.dyashin.dto.AttemptRequestDTO;
import com.dyashin.dto.AttemptResponseDTO;
import com.dyashin.services.AttemptService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/attempts")
@RequiredArgsConstructor
@CrossOrigin("http://localhost:5173/")
public class AttemptController {
    private final AttemptService attemptService;

    //Start attempt
    @PostMapping("/start")
    public ResponseEntity<AttemptResponseDTO> startAttempt(@Valid @RequestBody AttemptRequestDTO dto){
        AttemptResponseDTO attemptResponseDTO = attemptService.startAttempt(dto);
        return ResponseEntity.status(HttpStatus.OK).body(attemptResponseDTO);
    }

    //Get active attempt
    @GetMapping("/active/{userId}")
    public ResponseEntity<AttemptResponseDTO> getActiveAttempt(@PathVariable Long userId){
        AttemptResponseDTO response = attemptService.getActiveAttempt(userId);
        return ResponseEntity.ok(response);
    }

    //Get attempt
    @GetMapping("/{attemptId}")
    public ResponseEntity<AttemptResponseDTO> getAttempt(@PathVariable Long attemptId ){
        AttemptResponseDTO response = attemptService.getAttemptById(attemptId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    //Submit
    @PostMapping("/{attemptId}/submit")
    public ResponseEntity<String> submitAttempt(@PathVariable Long attemptId){
        attemptService.submitAttempt(attemptId);
        return ResponseEntity.status(HttpStatus.OK).body("Attempt submitted successfully");
    }

    //Auto-submit
    @PostMapping("/{attemptId}/auto-submit")
    public ResponseEntity<String> autoSubmit(@PathVariable Long attemptId){
        attemptService.autoSubmit(attemptId);
        return ResponseEntity.ok("Attempt auto submitted");
    }

    //Tab switch
    @PostMapping("/{attemptId}/tab-switch")
    public ResponseEntity<String> tabSwitch(@PathVariable Long attemptId){
        String response = attemptService.incrementTabSwitch(attemptId);
        return ResponseEntity.ok(response);
    }

    //Remaining Time
    @GetMapping("/{attemptId}/remaining-time")
    public ResponseEntity<Long> getRemainingTIme(@PathVariable Long attemptId ){
        return ResponseEntity.ok(attemptService.getRemainingTime(attemptId));
    }

    @PostMapping("/{attemptId}/pause")
    public ResponseEntity<String> pauseAttempt(@PathVariable Long attemptId){
        attemptService.pauseAttempt(attemptId);
        return ResponseEntity.ok("Attempt paused");
    }

    @PostMapping("/{attemptId}/resume")
    public ResponseEntity<String> resumeAttempt(@PathVariable Long attemptId){
        attemptService.resumeAttempt(attemptId);
        return ResponseEntity.ok("Attempt resumed");
    }
}
