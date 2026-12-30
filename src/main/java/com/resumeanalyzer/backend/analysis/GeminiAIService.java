
package com.resumeanalyzer.backend.analysis;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;

@Service
public class GeminiAIService {

    private static final Logger logger =
            LoggerFactory.getLogger(GeminiAIService.class);

    private final RestClient restClient;
    private final String apiKey;
    private final String apiUrl;

    public GeminiAIService(
            @Value("${gemini.api.key}") String apiKey,
            @Value("${gemini.api.url}") String apiUrl) {

        this.restClient = RestClient.builder().build();
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
    }

    public String generateResponse(String prompt) {

        try {

            Map<String, Object> requestBody = Map.of(
                    "contents",
                    List.of(
                            Map.of(
                                    "parts",
                                    List.of(
                                            Map.of("text", prompt)
                                    )
                            )
                    )
            );

            Map response = restClient.post()
                    .uri(apiUrl)
                    .header("x-goog-api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .body(requestBody)
                    .retrieve()
                    .body(Map.class);

            if (response == null) {
                return "Gemini returned an empty response. Please try again.";
            }

            List candidates = (List) response.get("candidates");

            if (candidates == null || candidates.isEmpty()) {
                logger.error("Gemini returned no candidates. Response: {}", response);
                return "Gemini could not generate a response. Please try again.";
            }

            Map candidate = (Map) candidates.get(0);
            Map content = (Map) candidate.get("content");

            if (content == null) {
                return "Gemini did not return any text. Please try again.";
            }

            List parts = (List) content.get("parts");

            if (parts == null || parts.isEmpty()) {
                return "Gemini returned no text. Please try again.";
            }

            Map firstPart = (Map) parts.get(0);
            Object text = firstPart.get("text");

            if (text == null) {
                return "Gemini returned no readable text. Please try again.";
            }

            return text.toString();

        } catch (RestClientResponseException e) {

            // Print the actual Gemini API error in IntelliJ
            logger.error("Gemini API HTTP Error: {}", e.getStatusCode());
            logger.error("Gemini API Error Response: {}", e.getResponseBodyAsString());

            int statusCode = e.getStatusCode().value();

            if (statusCode == 503) {
                return "Gemini AI is temporarily busy. Please try again in a few minutes.";
            }

            if (statusCode == 429) {
                return "Gemini API request limit reached. Please try again later.";
            }

            if (statusCode == 400) {
                return "Gemini rejected the request. Please check the model and request configuration.";
            }

            if (statusCode == 401 || statusCode == 403) {
                return "Gemini API authentication failed. Please check the API key and permissions.";
            }

            return "Gemini API error (HTTP " + statusCode + "). Please try again later.";

        } catch (Exception e) {

            // Print the complete unexpected error in IntelliJ
            logger.error("Unexpected error while calling Gemini AI", e);

            return "Unable to connect to Gemini AI. Please try again later.";
        }
    }
}
