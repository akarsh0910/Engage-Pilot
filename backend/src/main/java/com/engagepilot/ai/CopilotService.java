package com.engagepilot.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CopilotService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CopilotResponse generateWorkflow(String userPrompt) {
        try {
            String fullUrl = apiUrl + "?key=" + apiKey;

            String systemInstruction = "You are an Instagram automation compiler. " +
                    "Extract the best single-word trigger keyword from the user's prompt. " +
                    "Generate a friendly, high-converting private DM as the responseMessage. " +
                    "Generate 3 short, distinct public comment replies. " +
                    "Output ONLY raw JSON matching this structure: { \"triggerKeyword\": \"\", \"responseMessage\": \"\", \"publicReplyVariations\": [] }.";

            String combinedPrompt = systemInstruction + "\n\nUser Prompt: " + userPrompt;

            // Construct Gemini API JSON body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("contents", List.of(
                    Map.of("parts", List.of(
                            Map.of("text", combinedPrompt)
                    ))
            ));
            // Force JSON output
            requestBody.put("generationConfig", Map.of(
                    "responseMimeType", "application/json"
            ));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            String rawResponse = restTemplate.postForObject(fullUrl, request, String.class);

            // Parse the response
            JsonNode rootNode = objectMapper.readTree(rawResponse);
            String jsonOutput = rootNode.path("candidates").get(0)
                    .path("content").path("parts").get(0)
                    .path("text").asText();

            return objectMapper.readValue(jsonOutput, CopilotResponse.class);

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate workflow via Gemini API", e);
        }
    }
}