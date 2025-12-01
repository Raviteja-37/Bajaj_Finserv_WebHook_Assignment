package com.bajaj.webhookapp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class StartupRunner implements CommandLineRunner {

    private static final String GENERATE_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    @Override
    public void run(String... args) throws Exception {

        RestTemplate restTemplate = new RestTemplate();

        // Body
        String body = """
                {
                    "name": "John Doe",
                    "regNo": "REG12347",
                    "email": "john@example.com"
                }
                """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        // 1. POST generate webhook
        ResponseEntity<String> response =
                restTemplate.postForEntity(GENERATE_URL, entity, String.class);

        System.out.println("Response: " + response.getBody());

        ObjectMapper mapper = new ObjectMapper();
        JsonNode json = mapper.readTree(response.getBody());

        String webhookUrl = json.get("webhook").asText();
        String accessToken = json.get("accessToken").asText();

        // TODO: Solve SQL problem
        String finalQuery = "SELECT * FROM table;";

        // 2. Submit final query
        submitFinalQuery(restTemplate, webhookUrl, accessToken, finalQuery);
    }

    private void submitFinalQuery(RestTemplate restTemplate,
                                  String webhookUrl,
                                  String accessToken,
                                  String query) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", accessToken);

        String body = "{ \"finalQuery\": \"" + query + "\" }";

        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        ResponseEntity<String> response =
                restTemplate.postForEntity(webhookUrl, entity, String.class);

        System.out.println("Submit Response: " + response.getBody());
    }
}
