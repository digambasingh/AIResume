package com.digambarsoftwaresolutions.resume.service;

import com.digambarsoftwaresolutions.resume.dto.UserPrincipal;
import com.digambarsoftwaresolutions.resume.dto.requestdto.ResumeRequestDTO;
import com.digambarsoftwaresolutions.resume.dto.responsedto.ResumeResponseDTO;
import com.digambarsoftwaresolutions.resume.entity.ResumeEntity;
import com.digambarsoftwaresolutions.resume.entity.ResumeStatus;
import com.digambarsoftwaresolutions.resume.entity.TemplateType;
import com.digambarsoftwaresolutions.resume.repository.ResumeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ResumeServiceTest {

    @Mock
    private ResumeRepository resumeRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private ResumeService resumeService;

    private UserPrincipal user;
    private ResumeRequestDTO requestDTO;
    private ResumeEntity resumeEntity;

    @BeforeEach
    void setUp() {
        user = new UserPrincipal(1L, "test@example.com");
        
        requestDTO = new ResumeRequestDTO();
        requestDTO.setTitle("Software Engineer Resume");
        requestDTO.setTemplateType(TemplateType.MODERNCV);
        requestDTO.setCvData("{}");
        
        resumeEntity = ResumeEntity.builder()
                .id(1L)
                .userId(1L)
                .title("Software Engineer Resume")
                .templateType(TemplateType.MODERNCV)
                .cvData("{}")
                .status(ResumeStatus.DRAFT)
                .isPublic(false)
                .isDeleted(false)
                .build();
    }

    @Test
    void createResume_Success() {
        when(resumeRepository.save(any(ResumeEntity.class))).thenReturn(resumeEntity);

        ResumeResponseDTO response = resumeService.createResume(user, requestDTO);

        assertNotNull(response);
        assertEquals("Software Engineer Resume", response.getTitle());
        verify(resumeRepository, times(1)).save(any(ResumeEntity.class));
        verify(rabbitTemplate, times(1)).convertAndSend(anyString(), anyString(), anyMap());
    }

    @Test
    void getResumeById_Success() {
        when(resumeRepository.findByIdAndUserIdAndIsDeletedFalse(1L, 1L)).thenReturn(Optional.of(resumeEntity));

        ResumeResponseDTO response = resumeService.getResumeById(1L, user);

        assertNotNull(response);
        assertEquals(1L, response.getId());
    }

    @Test
    void getResumeById_NotFound() {
        when(resumeRepository.findByIdAndUserIdAndIsDeletedFalse(1L, 1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> resumeService.getResumeById(1L, user));
    }
}
