package com.digambarsoftwaresolutions.resume.dto.requestdto;


import com.digambarsoftwaresolutions.resume.entity.ResumeStatus;
import com.digambarsoftwaresolutions.resume.entity.TemplateType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ResumeRequestDTO {
    @NotBlank(message = "Title is required")
    private String title;

    @NotNull(message = "Template type is required")
    private TemplateType templateType;

    @NotBlank(message = "CV Data is required")
    private String cvData;
    
    private ResumeStatus status;
    private Boolean isPublic;
}
