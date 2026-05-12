package com.digambarsoftwaresolutions.jobmatch.service.impl;

import com.digambarsoftwaresolutions.jobmatch.client.AdzunaClient;
import com.digambarsoftwaresolutions.jobmatch.dto.UserPrincipal;
import com.digambarsoftwaresolutions.jobmatch.entity.JobMatch;
import com.digambarsoftwaresolutions.jobmatch.repository.JobMatchRepository;
import com.digambarsoftwaresolutions.jobmatch.service.JobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobMatchRepository jobMatchRepository;
    private final AdzunaClient adzunaClient;

    @Override
    @Transactional
    public List<JobMatch> fetchAndMatchJobs(UserPrincipal user, Long resumeId, String title, String location) {
        log.info("Fetching jobs for title: {}, location: {}", title, location);
        List<AdzunaClient.AdzunaJob> externalJobs = adzunaClient.searchJobs(title, location);

        if (externalJobs.isEmpty()) {
            return new ArrayList<>();
        }

        // Get all existing bookmarks for this user to mark them in search results
        List<JobMatch> userBookmarks = jobMatchRepository.findBookmarksByUserId(user.getUserId());
        Map<String, JobMatch> bookmarkMap = userBookmarks.stream()
                .filter(b -> b.getJobUrl() != null)
                .collect(Collectors.toMap(JobMatch::getJobUrl, b -> b, (existing, replacement) -> existing));

        List<JobMatch> matches = externalJobs.stream().map(ej -> {
            String jobUrl = ej.getRedirectUrl();
            String cleanTitle = ej.getTitle() != null ? ej.getTitle().replaceAll("<[^>]*>", "") : "Untitled Job";

            JobMatch existingBookmark = bookmarkMap.get(jobUrl);

            return JobMatch.builder()
                    .id(existingBookmark != null ? existingBookmark.getId() : null)
                    .userId(user.getUserId())
                    .resumeId(resumeId)
                    .jobTitle(cleanTitle)
                    .company(ej.getCompany() != null ? ej.getCompany() : "Unknown Company")
                    .location(ej.getLocation() != null ? ej.getLocation() : "Remote")
                    .description(ej.getDescription())
                    .jobUrl(jobUrl)
                    .relevanceScore(calculateMockRelevance(cleanTitle, title))
                    .isBookmarked(existingBookmark != null)
                    .build();
        }).collect(Collectors.toList());

        return matches;
    }

    private Double calculateMockRelevance(String jobTitle, String searchTitle) {
        if (searchTitle == null || searchTitle.trim().isEmpty() || jobTitle == null)
            return 70.0;
        
        String cleanSearch = searchTitle.trim().toLowerCase();
        String cleanJob = jobTitle.toLowerCase();
        
        if (cleanJob.contains(cleanSearch))
            return 95.0;
        return 75.0;
    }

    @Override
    @Transactional
    public JobMatch toggleBookmark(UserPrincipal user, JobMatch job) {
        log.debug("Toggling bookmark for user: {}", user.getEmail());

        if (job.getId() != null) {
            // Find existing job and ensure it belongs to the current user
            return jobMatchRepository.findById(job.getId()).map(j -> {
                if (j.getUserId() == null || !j.getUserId().equals(user.getUserId())) {
                    throw new RuntimeException("Unauthorized: This job bookmark does not belong to you.");
                }
                boolean currentStatus = j.getIsBookmarked() != null ? j.getIsBookmarked() : false;
                j.setIsBookmarked(!currentStatus);
                return jobMatchRepository.save(j);
            }).orElseGet(() -> {
                job.setId(null);
                return saveNewBookmark(user, job);
            });
        } else {
            return saveNewBookmark(user, job);
        }
    }

    private JobMatch saveNewBookmark(UserPrincipal user, JobMatch job) {
        JobMatch newJob = JobMatch.builder()
                .userId(user.getUserId())
                .jobTitle(job.getJobTitle() != null ? job.getJobTitle() : "Untitled Job")
                .company(job.getCompany() != null ? job.getCompany() : "Unknown Company")
                .location(job.getLocation() != null ? job.getLocation() : "Remote")
                .description(job.getDescription())
                .jobUrl(job.getJobUrl() != null ? job.getJobUrl() : "#")
                .relevanceScore(job.getRelevanceScore() != null ? job.getRelevanceScore() : 0.0)
                .isBookmarked(true)
                .createdAt(java.time.LocalDateTime.now())
                .build();

        return jobMatchRepository.save(newJob);
    }

    @Override
    public List<JobMatch> getBookmarkedJobs(UserPrincipal user) {
        return jobMatchRepository.findBookmarksByUserId(user.getUserId());
    }

    @Override
    public Map<String, Object> calculateFitScore(Long resumeId, String jobDescription) {
        // Mock score calculation
        return Map.of(
                "score", 78,
                "missingSkills", List.of("Kubernetes", "GraphQL"),
                "recommendations", "Add more focus on cloud architecture.");
    }
}
