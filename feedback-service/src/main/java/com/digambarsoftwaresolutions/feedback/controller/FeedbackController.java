package com.digambarsoftwaresolutions.feedback.controller;


import com.digambarsoftwaresolutions.feedback.dto.UserPrincipal;
import com.digambarsoftwaresolutions.feedback.dto.responsedto.ApiResponse;
import com.digambarsoftwaresolutions.feedback.dto.requestdto.FeedbackRequestDTO;
import com.digambarsoftwaresolutions.feedback.dto.responsedto.FeedbackResponseDTO;
import com.digambarsoftwaresolutions.feedback.entity.Feedback;
import com.digambarsoftwaresolutions.feedback.repository.FeedbackRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackRepository feedbackRepository;

    @PostMapping("/submitfeedback")
    public ResponseEntity<ApiResponse<FeedbackResponseDTO>> submitFeedback(
            @AuthenticationPrincipal UserPrincipal user,
            @Valid @RequestBody FeedbackRequestDTO feedbackRequestDTO) {
        
        Feedback feedback = Feedback.builder()
                .userId(user.getUserId())
                .content(feedbackRequestDTO.getContent())
                .userEmail(user.getEmail()) // Use email from authenticated user
                .build();
        
        Feedback savedFeedback = feedbackRepository.save(feedback);
        
        FeedbackResponseDTO responseDTO = FeedbackResponseDTO.builder()
                .id(savedFeedback.getId())
                .userId(savedFeedback.getUserId())
                .content(savedFeedback.getContent())
                .userEmail(savedFeedback.getUserEmail())
                .createdAt(savedFeedback.getCreatedAt())
                .build();
        
        return ResponseEntity.ok(ApiResponse.success("Feedback submitted successfully", responseDTO));
    }
}
