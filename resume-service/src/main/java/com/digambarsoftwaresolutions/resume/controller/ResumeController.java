package com.digambarsoftwaresolutions.resume.controller;

import com.digambarsoftwaresolutions.resume.dto.UserPrincipal;
import com.digambarsoftwaresolutions.resume.dto.requestdto.ResumeRequestDTO;
import com.digambarsoftwaresolutions.resume.dto.responsedto.ApiResponse;
import com.digambarsoftwaresolutions.resume.dto.responsedto.ResumeResponseDTO;
import com.digambarsoftwaresolutions.resume.entity.ResumeStatus;
import com.digambarsoftwaresolutions.resume.entity.TemplateType;
import com.digambarsoftwaresolutions.resume.service.ResumeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping
    public ResponseEntity<ApiResponse<ResumeResponseDTO>> createResume(
            @AuthenticationPrincipal UserPrincipal user,
            @Valid @RequestBody ResumeRequestDTO request) {

        ResumeResponseDTO saved = resumeService.createResume(user, request);
        return ResponseEntity.ok(ApiResponse.success("Resume created successfully", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ResumeResponseDTO>> updateResume(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal user,
            @Valid @RequestBody ResumeRequestDTO request) {

        ResumeResponseDTO updated = resumeService.updateResume(id, user, request);
        return ResponseEntity.ok(ApiResponse.success("Resume updated successfully", updated));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResumeResponseDTO>> getResumeById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal user) {

        ResumeResponseDTO resume = resumeService.getResumeById(id, user);
        return ResponseEntity.ok(ApiResponse.success("Resume fetched successfully", resume));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ResumeResponseDTO>>> getUserResumes(
            @AuthenticationPrincipal UserPrincipal user) {
        
        List<ResumeResponseDTO> resumes = resumeService.getUserResumes(user.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Resumes fetched successfully", resumes));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteResume(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal user) {

        resumeService.deleteResume(id, user);
        return ResponseEntity.ok(ApiResponse.success("Resume deleted successfully", null));
    }

    @PatchMapping("/{id}/template")
    public ResponseEntity<ApiResponse<ResumeResponseDTO>> selectTemplate(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam TemplateType templateType) {

        ResumeResponseDTO updated = resumeService.updateTemplate(id, user, templateType);
        return ResponseEntity.ok(ApiResponse.success("Template updated successfully", updated));
    }

    @PatchMapping("/{id}/visibility")
    public ResponseEntity<ApiResponse<ResumeResponseDTO>> toggleVisibility(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal user) {

        ResumeResponseDTO updated = resumeService.toggleVisibility(id, user);
        String message = updated.getIsPublic() ? "Resume published" : "Resume unpublished";
        return ResponseEntity.ok(ApiResponse.success(message, updated));
    }

    @GetMapping("/public")
    public ResponseEntity<ApiResponse<List<ResumeResponseDTO>>> getPublicResumes() {
        return ResponseEntity.ok(ApiResponse.success("Public resumes fetched", resumeService.getPublicResumes()));
    }

    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getResumeAnalytics() {
        return ResponseEntity.ok(ApiResponse.success(resumeService.getResumeAnalytics()));
    }
}
