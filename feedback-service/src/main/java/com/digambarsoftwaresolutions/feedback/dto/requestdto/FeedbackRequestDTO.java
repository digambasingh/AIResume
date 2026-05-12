package com.digambarsoftwaresolutions.feedback.dto.requestdto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FeedbackRequestDTO {
    @NotBlank(message = "Feedback form can not be Empty")
    private String content;
    private String email;
}
