package com.digambarsoftwaresolutions.jobmatch.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class AdzunaClient {

    private final WebClient webClient;

    public AdzunaClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    @Value("${adzuna.app.id}")
    private String appId;

    @Value("${adzuna.app.key}")
    private String apiKey;

    @Value("${adzuna.country:in}")
    private String country;

    private static final String BASE_URL = "https://api.adzuna.com/v1/api/jobs/%s/search/1";

    @CircuitBreaker(name = "adzunaApi", fallbackMethod = "fallbackSearchJobs")
    public List<AdzunaJob> searchJobs(String title, String location) {
        if (appId == null || apiKey == null || "YOUR_ADZUNA_APP_ID".equals(appId.trim())) {
            return Collections.emptyList();
        }

        String cleanAppId = appId.trim();
        String cleanApiKey = apiKey.trim();

        String url = String.format(BASE_URL, country != null ? country.trim() : "in");
        
        String cleanTitle = (title == null || title.trim().isEmpty()) ? "Software Engineer" : title.trim();
        
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url)
                .queryParam("app_id", cleanAppId)
                .queryParam("app_key", cleanApiKey)
                .queryParam("results_per_page", 10)
                .queryParam("what", cleanTitle);

        if (location != null && !location.trim().isEmpty()) {
            builder.queryParam("where", location.trim());
        }

        try {
            java.net.URI uri = builder.build().toUri();
            System.out.println("Calling Adzuna API with WebClient & Circuit Breaker: " + uri.toString().replaceAll("app_key=[^&]+", "app_key=***"));
            
            Map<String, Object> response = webClient.get()
                    .uri(uri)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block(); // Blocking here for simplicity in a non-reactive controller context

            if (response != null && response.containsKey("results")) {
                List<Map<String, Object>> results = (List<Map<String, Object>>) response.get("results");
                if (results != null) {
                    return results.stream()
                        .filter(java.util.Objects::nonNull)
                        .map(this::mapToAdzunaJob)
                        .collect(Collectors.toList());
                }
            }
        } catch (Exception e) {
            System.err.println("API Connection Error: " + e.getMessage());
            throw e; // Rethrow to trigger circuit breaker
        }

        return Collections.emptyList();
    }

    // Fallback method for Circuit Breaker
    public List<AdzunaJob> fallbackSearchJobs(String title, String location, Throwable t) {
        System.err.println("Circuit Breaker Active: Falling back for Adzuna API. Error: " + t.getMessage());
        return Collections.emptyList();
    }

    private AdzunaJob mapToAdzunaJob(Map<String, Object> result) {
        AdzunaJob job = new AdzunaJob();
        job.setTitle((String) result.get("title"));
        job.setDescription((String) result.get("description"));
        job.setRedirectUrl((String) result.get("redirect_url"));
        
        Map<String, Object> company = (Map<String, Object>) result.get("company");
        if (company != null) {
            job.setCompany((String) company.get("display_name"));
        }

        Map<String, Object> location = (Map<String, Object>) result.get("location");
        if (location != null) {
            job.setLocation((String) location.get("display_name"));
        }

        return job;
    }

    @Data
    public static class AdzunaJob {
        private String title;
        private String company;
        private String location;
        private String description;
        private String redirectUrl;
    }
}
