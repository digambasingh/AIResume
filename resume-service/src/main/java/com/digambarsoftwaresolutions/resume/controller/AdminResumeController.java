package com.digambarsoftwaresolutions.resume.controller;

import com.digambarsoftwaresolutions.resume.dto.responsedto.ApiResponse;
import com.digambarsoftwaresolutions.resume.dto.responsedto.ResumeResponseDTO;
import com.digambarsoftwaresolutions.resume.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/resumes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminResumeController {

    private final ResumeService resumeService;

    @GetMapping("/public")
    public ResponseEntity<ApiResponse<List<ResumeResponseDTO>>> getAllPublicResumes() {
        return ResponseEntity.ok(ApiResponse.success("Public resumes fetched", resumeService.getPublicResumes()));
    }

    @PatchMapping("/{id}/unpublish")
    public ResponseEntity<ApiResponse<Void>> forceUnpublish(@PathVariable Long id) {
        resumeService.forceUnpublish(id);
        return ResponseEntity.ok(ApiResponse.success("Resume unpublished by admin", null));
    }
}
