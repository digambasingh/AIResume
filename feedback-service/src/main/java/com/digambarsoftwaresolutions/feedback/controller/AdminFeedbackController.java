package com.digambarsoftwaresolutions.feedback.controller;

import com.digambarsoftwaresolutions.feedback.dto.responsedto.ApiResponse;
import com.digambarsoftwaresolutions.feedback.dto.responsedto.FeedbackResponseDTO;
import com.digambarsoftwaresolutions.feedback.entity.Feedback;
import com.digambarsoftwaresolutions.feedback.repository.FeedbackRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/feedback/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Feedback", description = "Admin Feedback Management APIs")
public class AdminFeedbackController {

    private final FeedbackRepository feedbackRepository;

    @GetMapping("/getfeedback/{email}")
    @Operation(summary = "Get all feedback from a specific user email")
    public ResponseEntity<ApiResponse<List<FeedbackResponseDTO>>> getFeedbackByEmail(@PathVariable String email) {
        List<Feedback> feedbacks = feedbackRepository.findByUserEmail(email);
        List<FeedbackResponseDTO> response = feedbacks.stream()
                .map(f -> FeedbackResponseDTO.builder()
                        .id(f.getId())
                        .userId(f.getUserId())
                        .content(f.getContent())
                        .userEmail(f.getUserEmail())
                        .createdAt(f.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/all")
    @Operation(summary = "Get all feedback")
    public ResponseEntity<ApiResponse<List<FeedbackResponseDTO>>> getAllFeedback() {
        List<Feedback> feedbacks = feedbackRepository.findAll();
        List<FeedbackResponseDTO> response = feedbacks.stream()
                .map(f -> FeedbackResponseDTO.builder()
                        .id(f.getId())
                        .userId(f.getUserId())
                        .content(f.getContent())
                        .userEmail(f.getUserEmail())
                        .createdAt(f.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
