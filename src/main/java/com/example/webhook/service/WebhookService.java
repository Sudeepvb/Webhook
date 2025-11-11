package com.example.webhook.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
        import com.example.webhook.model.GenerateWebhookRequest;
import com.example.webhook.model.GenerateWebhookResponse;
import com.example.webhook.model.FinalQueryRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class WebhookService {
    private static final Logger logger = LoggerFactory.getLogger(WebhookService.class);

    // Endpoints from the task
    private static final String GENERATE_WEBHOOK_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    // The second POST will be to the returned webhook URL (from response)

    // Put the final SQL query string here (single line or escaped multiline)
    private static final String FINAL_SQL_QUERY =
            "SELECT e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME, " +
                    "COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT " +
                    "FROM EMPLOYEE e1 " +
                    "JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID " +
                    "LEFT JOIN EMPLOYEE e2 ON e1.DEPARTMENT = e2.DEPARTMENT AND e2.DOB > e1.DOB " +
                    "GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME " +
                    "ORDER BY e1.EMP_ID DESC;";

    private final RestTemplate restTemplate;

    public WebhookService() {
        this.restTemplate = new RestTemplate();
    }

    public void executeFlow() {
        try {
            logger.info("Starting webhook generation flow...");

            // 1) Build request body
            GenerateWebhookRequest requestBody =
                    new GenerateWebhookRequest("John Doe", "REG12347", "john@example.com");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<GenerateWebhookRequest> requestEntity = new HttpEntity<>(requestBody, headers);

            // 2) Call generateWebhook
            logger.info("Calling generateWebhook endpoint: {}", GENERATE_WEBHOOK_URL);
            ResponseEntity<GenerateWebhookResponse> generateResponse =
                    restTemplate.postForEntity(GENERATE_WEBHOOK_URL, requestEntity, GenerateWebhookResponse.class);

            if (generateResponse.getStatusCode() != HttpStatus.OK) {
                logger.error("generateWebhook returned non-OK status: {}", generateResponse.getStatusCode());
                return;
            }

            GenerateWebhookResponse body = generateResponse.getBody();
            if (body == null || body.getWebhook() == null || body.getAccessToken() == null) {
                logger.error("generateWebhook response missing webhook or accessToken. Response body: {}", body);
                return;
            }

            String webhookUrl = body.getWebhook();
            String accessToken = body.getAccessToken();

            logger.info("Received webhook URL: {}", webhookUrl);
            logger.info("Received accessToken (truncated): {}", accessToken.length() > 10 ? accessToken.substring(0,10) + "..." : accessToken);

            // 3) Prepare final query request
            FinalQueryRequest finalQueryRequest = new FinalQueryRequest(FINAL_SQL_QUERY);

            HttpHeaders secondHeaders = new HttpHeaders();
            secondHeaders.setContentType(MediaType.APPLICATION_JSON);

            // Per the task: use JWT in Authorization header. The task shows "Authorization : < accessToken >"
            // Some APIs expect "Bearer <token>", but we'll use exactly the token string as instructed.
            secondHeaders.set("Authorization", accessToken);

            HttpEntity<FinalQueryRequest> secondEntity = new HttpEntity<>(finalQueryRequest, secondHeaders);

            logger.info("Sending final query to webhook...");
            ResponseEntity<String> secondResponse = restTemplate.postForEntity(webhookUrl, secondEntity, String.class);

            logger.info("Webhook response status: {}", secondResponse.getStatusCode());
            logger.info("Webhook response body: {}", secondResponse.getBody());

        } catch (Exception ex) {
            logger.error("Exception during webhook flow", ex);
        }
    }
}