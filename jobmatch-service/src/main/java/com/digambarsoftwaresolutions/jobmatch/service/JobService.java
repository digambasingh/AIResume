package com.digambarsoftwaresolutions.jobmatch.service;

import com.digambarsoftwaresolutions.jobmatch.dto.UserPrincipal;
import com.digambarsoftwaresolutions.jobmatch.entity.JobMatch;

import java.util.List;
import java.util.Map;

public interface JobService {
    List<JobMatch> fetchAndMatchJobs(UserPrincipal user, Long resumeId, String title, String location);
    JobMatch toggleBookmark(UserPrincipal user, JobMatch job);
    List<JobMatch> getBookmarkedJobs(UserPrincipal user);
    Map<String, Object> calculateFitScore(Long resumeId, String jobDescription);
}
