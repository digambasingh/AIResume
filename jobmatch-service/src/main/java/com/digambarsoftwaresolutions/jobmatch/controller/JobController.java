package com.digambarsoftwaresolutions.jobmatch.controller;

import com.digambarsoftwaresolutions.jobmatch.dto.UserPrincipal;
import com.digambarsoftwaresolutions.jobmatch.dto.responsedto.ApiResponse;
import com.digambarsoftwaresolutions.jobmatch.entity.JobMatch;
import com.digambarsoftwaresolutions.jobmatch.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<JobMatch>>> searchJobs(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam(required = false) Long resumeId,
            @RequestParam String title,
            @RequestParam String location) {
        
        List<JobMatch> jobs = jobService.fetchAndMatchJobs(user, resumeId, title, location);
        return ResponseEntity.ok(ApiResponse.success("Jobs fetched", jobs));
    }

    @PostMapping("/toggle-bookmark")
    public ResponseEntity<ApiResponse<JobMatch>> toggleBookmark(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestBody JobMatch job) {
        try {
            JobMatch updated = jobService.toggleBookmark(user, job);
            return ResponseEntity.ok(ApiResponse.success("Job bookmark status updated", updated));
        } catch (Exception e) {
            e.printStackTrace();
            String errorMessage = e.getMessage() != null ? e.getMessage() : e.getClass().getName();
            return ResponseEntity.status(500).body(ApiResponse.error("Failed to toggle bookmark: " + errorMessage));
        }
    }

    @GetMapping("/bookmarks")
    public ResponseEntity<ApiResponse<List<JobMatch>>> getBookmarks(@AuthenticationPrincipal UserPrincipal user) {
        List<JobMatch> bookmarks = jobService.getBookmarkedJobs(user);
        return ResponseEntity.ok(ApiResponse.success("Bookmarks fetched", bookmarks));
    }

    @PostMapping("/fit-score")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getFitScore(
            @RequestParam Long resumeId,
            @RequestBody Map<String, String> request) {
        
        Map<String, Object> score = jobService.calculateFitScore(resumeId, request.get("jobDescription"));
        return ResponseEntity.ok(ApiResponse.success("Fit score calculated", score));
    }
}
