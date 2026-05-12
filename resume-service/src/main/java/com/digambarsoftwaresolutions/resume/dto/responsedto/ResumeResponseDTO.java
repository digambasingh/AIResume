package com.digambarsoftwaresolutions.resume.dto.responsedto;


import com.digambarsoftwaresolutions.resume.entity.ResumeStatus;
import com.digambarsoftwaresolutions.resume.entity.TemplateType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ResumeResponseDTO {
    private Long id;
    private Long userId;
    private String title;
    private TemplateType templateType;
    private String cvData;
    private ResumeStatus status;
    private Integer version;
    private Boolean isDeleted;
    private Boolean isPublic;
    private String pdfUrl;
    private String shareLink;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
