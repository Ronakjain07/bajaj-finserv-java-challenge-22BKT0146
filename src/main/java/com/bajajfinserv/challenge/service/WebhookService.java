package com.bajajfinserv.challenge.service;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.bajajfinserv.challenge.model.SolutionRequest;
import com.bajajfinserv.challenge.model.WebhookRequest;
import com.bajajfinserv.challenge.model.WebhookResponse;

import jakarta.annotation.PostConstruct;

@Service
public class WebhookService {

    private final RestTemplate restTemplate;

    public WebhookService() {
        this.restTemplate = new RestTemplate();
    }

    @PostConstruct
    public void executeChallenge() {
        try {
            // Step 1: Generate webhook
            WebhookResponse webhookResponse = generateWebhook();

            // Step 2: Solve SQL problem based on regNo
            String sqlSolution = solveSqlProblem("22BKT0146"); // Using example regNo

            // Step 3: Submit solution
            submitSolution(webhookResponse.getWebhook(), webhookResponse.getAccessToken(), sqlSolution);

        } catch (Exception e) {
            System.err.println("Error executing challenge: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private WebhookResponse generateWebhook() {
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        WebhookRequest request = new WebhookRequest("Ronak Jain", "22BKT0146", "ronaktjain07@gmail.com");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<WebhookResponse> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, WebhookResponse.class);

            WebhookResponse webhookResponse = response.getBody();
            System.out.println("Webhook generated successfully:");
            System.out.println("Webhook URL: " + webhookResponse.getWebhook());
            System.out.println("Access Token: " + webhookResponse.getAccessToken());

            return webhookResponse;
        } catch (Exception e) {
            System.err.println("Error generating webhook: " + e.getMessage());
            throw new RuntimeException("Failed to generate webhook", e);
        }
    }

    private String solveSqlProblem(String regNo) {
        // Extract last two digits of regNo
        String lastTwoDigits = regNo.substring(regNo.length() - 2);
        int lastTwoDigitsInt = Integer.parseInt(lastTwoDigits);

        // Based on the problem statement and the image provided
        // This is Question 2 (even number) - calculating younger employees count
        String sqlQuery = """
            SELECT 
                e1.EMP_ID,
                e1.FIRST_NAME,
                e1.LAST_NAME,
                d.DEPARTMENT_NAME,
                COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT
            FROM EMPLOYEE e1
            JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID
            LEFT JOIN EMPLOYEE e2 ON e1.DEPARTMENT = e2.DEPARTMENT AND e2.DOB > e1.DOB
            GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME
            ORDER BY e1.EMP_ID DESC
            """;

        System.out.println("Generated SQL Query:");
        System.out.println(sqlQuery);

        return sqlQuery.trim();
    }

    private void submitSolution(String webhookUrl, String accessToken, String sqlQuery) {
        SolutionRequest solutionRequest = new SolutionRequest(sqlQuery);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", accessToken);

        HttpEntity<SolutionRequest> entity = new HttpEntity<>(solutionRequest, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    webhookUrl, HttpMethod.POST, entity, String.class);

            System.out.println("Solution submitted successfully!");
            System.out.println("Response: " + response.getBody());
            System.out.println("Status Code: " + response.getStatusCode());

        } catch (Exception e) {
            System.err.println("Error submitting solution: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
