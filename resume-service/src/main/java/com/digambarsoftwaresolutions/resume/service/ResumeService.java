package com.digambarsoftwaresolutions.resume.service;


import com.digambarsoftwaresolutions.resume.config.RabbitMQConfig;
import com.digambarsoftwaresolutions.resume.dto.UserPrincipal;
import com.digambarsoftwaresolutions.resume.dto.requestdto.ResumeRequestDTO;
import com.digambarsoftwaresolutions.resume.dto.responsedto.ResumeResponseDTO;
import com.digambarsoftwaresolutions.resume.entity.ResumeEntity;
import com.digambarsoftwaresolutions.resume.entity.ResumeStatus;
import com.digambarsoftwaresolutions.resume.entity.TemplateType;
import com.digambarsoftwaresolutions.resume.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResumeService {
    private final ResumeRepository resumeRepository;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public ResumeResponseDTO createResume(UserPrincipal user, ResumeRequestDTO request) {
        ResumeEntity resume = ResumeEntity.builder()
                .userId(user.getUserId())
                .title(request.getTitle())
                .templateType(request.getTemplateType())
                .cvData(request.getCvData())
                .status(request.getStatus() != null ? request.getStatus() : ResumeStatus.DRAFT)
                .isPublic(request.getIsPublic() != null ? request.getIsPublic() : false)
                .version(1)
                .isDeleted(false)
                .build();

        ResumeEntity saved = resumeRepository.save(resume);
        
        // Trigger background task asynchronously
        updateResumeAnalyticsAsync(user.getUserId());
        
        // Publish message to RabbitMQ
        publishResumeCreatedEvent(saved);
        
        return mapToResponseDTO(saved);
    }

    private void publishResumeCreatedEvent(ResumeEntity resume) {
        Map<String, Object> message = new HashMap<>();
        message.put("resumeId", resume.getId());
        message.put("userId", resume.getUserId());
        message.put("title", resume.getTitle());
        message.put("action", "CREATED");
        
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, message);
            System.out.println("Published resume created event to RabbitMQ for ID: " + resume.getId());
        } catch (Exception e) {
            System.err.println("Failed to publish RabbitMQ message: " + e.getMessage());
        }
    }

    @Async
    public void updateResumeAnalyticsAsync(Long userId) {
        // Simulate a heavy background task (e.g., updating user stats, sending data to data warehouse)
        try {
            Thread.sleep(2000); 
            System.out.println("Asynchronous task: Background analytics updated for user " + userId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Transactional
    public ResumeResponseDTO updateResume(Long id, UserPrincipal user, ResumeRequestDTO request) {
        ResumeEntity resume = resumeRepository.findByIdAndUserIdAndIsDeletedFalse(id, user.getUserId())
                .orElseThrow(() -> new RuntimeException("Resume not found"));

        resume.setTitle(request.getTitle());
        resume.setTemplateType(request.getTemplateType());
        resume.setCvData(request.getCvData());
        if (request.getStatus() != null) {
            resume.setStatus(request.getStatus());
        }
        if (request.getIsPublic() != null) {
            resume.setIsPublic(request.getIsPublic());
        }

        ResumeEntity updated = resumeRepository.save(resume);
        return mapToResponseDTO(updated);
    }

    public ResumeResponseDTO getResumeById(Long id, UserPrincipal user) {
        ResumeEntity resume = resumeRepository.findByIdAndUserIdAndIsDeletedFalse(id, user.getUserId())
                .orElseThrow(() -> new RuntimeException("Resume not found"));
        return mapToResponseDTO(resume);
    }

    public List<ResumeResponseDTO> getUserResumes(Long userId) {
        return resumeRepository.findByUserIdAndIsDeletedFalse(userId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteResume(Long id, UserPrincipal user) {
        ResumeEntity resume = resumeRepository.findByIdAndUserIdAndIsDeletedFalse(id, user.getUserId())
                .orElseThrow(() -> new RuntimeException("Resume not found"));
        resume.setIsDeleted(true);
        resumeRepository.save(resume);
    }

    @Transactional
    public ResumeResponseDTO updateTemplate(Long id, UserPrincipal user, TemplateType templateType) {
        ResumeEntity resume = resumeRepository.findByIdAndUserIdAndIsDeletedFalse(id, user.getUserId())
                .orElseThrow(() -> new RuntimeException("Resume not found"));
        resume.setTemplateType(templateType);
        ResumeEntity updated = resumeRepository.save(resume);
        return mapToResponseDTO(updated);
    }

    @Transactional
    public ResumeResponseDTO toggleVisibility(Long id, UserPrincipal user) {
        ResumeEntity resume = resumeRepository.findByIdAndUserIdAndIsDeletedFalse(id, user.getUserId())
                .orElseThrow(() -> new RuntimeException("Resume not found"));
        
        resume.setIsPublic(!resume.getIsPublic());
        
        ResumeEntity updated = resumeRepository.save(resume);
        return mapToResponseDTO(updated);
    }

    public List<ResumeResponseDTO> getPublicResumes() {
        return resumeRepository.findByIsPublicTrueAndIsDeletedFalse().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void forceUnpublish(Long id) {
        ResumeEntity resume = resumeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resume not found"));
        resume.setIsPublic(false);
        resumeRepository.save(resume);
    }

    public Map<String, Long> getResumeAnalytics() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalResumes", resumeRepository.countByIsDeletedFalse());
        stats.put("publicResumes", resumeRepository.countByIsPublicTrueAndIsDeletedFalse());
        return stats;
    }

    private ResumeResponseDTO mapToResponseDTO(ResumeEntity entity) {
        return ResumeResponseDTO.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .title(entity.getTitle())
                .templateType(entity.getTemplateType())
                .cvData(entity.getCvData())
                .status(entity.getStatus())
                .isPublic(entity.getIsPublic())
                .version(entity.getVersion())
                .isDeleted(entity.getIsDeleted())
                .pdfUrl(entity.getPdfUrl())
                .shareLink(entity.getShareLink())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
