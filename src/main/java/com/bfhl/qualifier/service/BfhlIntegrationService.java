package com.bfhl.qualifier.service;

import com.bfhl.qualifier.dto.SolutionRequest;
import com.bfhl.qualifier.dto.WebhookRequest;
import com.bfhl.qualifier.dto.WebhookResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class BfhlIntegrationService {

    private final RestTemplate restTemplate;

    @Value("${bfhl.candidate.name}")
    private String candidateName;

    @Value("${bfhl.candidate.reg-no}")
    private String candidateRegNo;

    @Value("${bfhl.candidate.email}")
    private String candidateEmail;

    @Value("${bfhl.api.generate-url}")
    private String generateWebhookUrl;

    @Value("${bfhl.sql-query}")
    private String sqlQuery;

    public void executeWorkflow() {
        log.info("Starting BFHL Java Qualifier workflow...");
        log.info("Candidate Info - Name: {}, RegNo: {}, Email: {}", candidateName, candidateRegNo, candidateEmail);

        try {
            // Step 1: Generate Webhook URL and Access Token
            WebhookResponse webhookResponse = generateWebhook();
            if (webhookResponse == null || webhookResponse.getWebhook() == null || webhookResponse.getAccessToken() == null) {
                throw new IllegalStateException("Failed to retrieve valid webhook URL and access token from API response.");
            }

            log.info("Successfully received webhook configuration.");
            log.debug("Webhook URL: {}", webhookResponse.getWebhook());
            log.debug("Access Token (Prefix): {}...", webhookResponse.getAccessToken().substring(0, Math.min(20, webhookResponse.getAccessToken().length())));

            // Step 2: Submit SQL solution to the webhook
            submitSolution(webhookResponse.getWebhook(), webhookResponse.getAccessToken());

            log.info("BFHL Java Qualifier workflow completed successfully!");
        } catch (Exception e) {
            log.error("An error occurred during workflow execution: {}", e.getMessage(), e);
            throw new RuntimeException("Workflow execution failed", e);
        }
    }

    private WebhookResponse generateWebhook() {
        log.info("Calling generate webhook API: {}", generateWebhookUrl);

        WebhookRequest request = WebhookRequest.builder()
                .name(candidateName)
                .regNo(candidateRegNo)
                .email(candidateEmail)
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);

        ResponseEntity<WebhookResponse> responseEntity = restTemplate.postForEntity(
                generateWebhookUrl,
                entity,
                WebhookResponse.class
        );

        log.info("Generate webhook response status: {}", responseEntity.getStatusCode());
        return responseEntity.getBody();
    }

    private void submitSolution(String webhookUrl, String accessToken) {
        log.info("Submitting SQL solution to webhook: {}", webhookUrl);

        SolutionRequest request = SolutionRequest.builder()
                .finalQuery(sqlQuery)
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        // Authorization header expects the raw access token directly
        headers.set(HttpHeaders.AUTHORIZATION, accessToken);

        HttpEntity<SolutionRequest> entity = new HttpEntity<>(request, headers);

        log.info("Submitting Query: {}", sqlQuery);
        ResponseEntity<String> responseEntity = restTemplate.postForEntity(
                webhookUrl,
                entity,
                String.class
        );

        log.info("Solution submission response status: {}", responseEntity.getStatusCode());
        log.info("Solution submission response body: {}", responseEntity.getBody());
    }
}
