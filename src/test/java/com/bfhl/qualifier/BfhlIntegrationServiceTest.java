package com.bfhl.qualifier;

import com.bfhl.qualifier.service.BfhlIntegrationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@SpringBootTest
@ActiveProfiles("test")
public class BfhlIntegrationServiceTest {

    @Autowired
    private BfhlIntegrationService integrationService;

    @Autowired
    private RestTemplate restTemplate;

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

    private MockRestServiceServer mockServer;

    @BeforeEach
    public void init() {
        mockServer = MockRestServiceServer.createServer(restTemplate);
    }

    @Test
    public void testExecuteWorkflowSuccess() {
        String mockWebhook = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/mock";
        String mockToken = "mockAccessToken";

        // 1. Expect generateWebhook call
        mockServer.expect(requestTo(generateWebhookUrl))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value(candidateName))
                .andExpect(jsonPath("$.regNo").value(candidateRegNo))
                .andExpect(jsonPath("$.email").value(candidateEmail))
                .andRespond(withSuccess(
                        "{\"webhook\":\"" + mockWebhook + "\",\"accessToken\":\"" + mockToken + "\"}",
                        MediaType.APPLICATION_JSON
                ));

        // 2. Expect submitSolution call to the mocked webhook URL
        mockServer.expect(requestTo(mockWebhook))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(header("Authorization", mockToken))
                .andExpect(jsonPath("$.finalQuery").value(sqlQuery))
                .andRespond(withSuccess("{\"status\":\"success\",\"message\":\"solution submitted successfully\"}", MediaType.APPLICATION_JSON));

        // Execute service call
        integrationService.executeWorkflow();

        // Verify matches
        mockServer.verify();
    }
}
