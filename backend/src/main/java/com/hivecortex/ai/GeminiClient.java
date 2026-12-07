package com.hivecortex.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.ai.exception.AiResponseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * Reusable wrapper for Google Gemini API.
 * Uses Gemini REST API (v1beta) with model `gemini-1.5-flash` (or configured model).
 * Sourced securely from `GEMINI_API_KEY` environment variable.
 * Enforces JSON mode via `response_mime_type: "application/json"`.
 */
@Component
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);
    private static final String DEFAULT_GEMINI_ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models";
    public static final int EMBEDDING_DIMENSIONS = 768;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String model;
    private final String embeddingModel;
    private final String apiBaseUrl;

    public GeminiClient(
            @Value("${gemini.api.key:${GEMINI_API_KEY:}}") String apiKey,
            @Value("${gemini.model:gemini-1.5-flash}") String model,
            @Value("${gemini.embedding-model:gemini-embedding-001}") String embeddingModel,
            @Value("${gemini.api.base-url:" + DEFAULT_GEMINI_ENDPOINT + "}") String apiBaseUrl
    ) {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
        this.apiKey = apiKey != null ? apiKey.trim() : "";
        this.model = model != null ? model.trim() : "gemini-1.5-flash";
        this.embeddingModel = embeddingModel != null ? embeddingModel.trim() : "gemini-embedding-001";
        this.apiBaseUrl = apiBaseUrl;
    }

    public String generateJson(String systemInstruction, String userPrompt) {
        if (apiKey.isEmpty()) {
            log.warn("GEMINI_API_KEY is not set or empty. Generating simulated fallback JSON.");
            throw new AiResponseException("AI_KEY_MISSING", "Gemini API key is not configured on this server.");
        }

        String url = String.format("%s/%s:generateContent?key=%s", apiBaseUrl, model, apiKey);

        try {
            Map<String, Object> requestBody = new HashMap<>();

            // System instructions if provided
            if (systemInstruction != null && !systemInstruction.isBlank()) {
                requestBody.put("system_instruction", Map.of(
                        "parts", List.of(Map.of("text", systemInstruction))
                ));
            }

            // Contents: user message
            requestBody.put("contents", List.of(
                    Map.of(
                            "role", "user",
                            "parts", List.of(Map.of("text", userPrompt))
                    )
            ));

            // Generation config forcing JSON output
            Map<String, Object> genConfig = new HashMap<>();
            genConfig.put("response_mime_type", "application/json");
            genConfig.put("temperature", 0.2);
            requestBody.put("generationConfig", genConfig);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new AiResponseException("AI_SERVICE_UNAVAILABLE", "Gemini API returned non-200 status: " + response.getStatusCode());
            }

            return extractTextFromGeminiResponse(response.getBody());
        } catch (AiResponseException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to generate content from Gemini API: {}", e.getMessage());
            throw new AiResponseException("AI_GATEWAY_ERROR", "Error communicating with AI service: " + e.getMessage(), e);
        }
    }

    private String extractTextFromGeminiResponse(String responseJson) {
        try {
            JsonNode root = objectMapper.readTree(responseJson);
            JsonNode candidates = root.path("candidates");
            if (candidates.isArray() && candidates.size() > 0) {
                JsonNode parts = candidates.get(0).path("content").path("parts");
                if (parts.isArray() && parts.size() > 0) {
                    return parts.get(0).path("text").asText();
                }
            }
            throw new AiResponseException("AI_MALFORMED_RESPONSE", "Gemini response did not contain text candidates");
        } catch (Exception e) {
            throw new AiResponseException("AI_MALFORMED_RESPONSE", "Failed to parse Gemini response JSON", e);
        }
    }

    public List<Double> embedText(String text, String taskType) {
        if (apiKey.isEmpty()) {
            throw new AiResponseException("AI_KEY_MISSING", "Gemini API key is not configured on this server.");
        }

        String url = String.format("%s/%s:embedContent?key=%s", apiBaseUrl, embeddingModel, apiKey);
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("model", "models/" + embeddingModel);
            body.put("content", Map.of("parts", List.of(Map.of("text", text))));
            body.put("outputDimensionality", EMBEDDING_DIMENSIONS);
            if (taskType != null && !taskType.isBlank()) {
                body.put("taskType", taskType);
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            ResponseEntity<String> response = restTemplate.postForEntity(url, new HttpEntity<>(body, headers), String.class);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new AiResponseException("AI_EMBEDDING_ERROR", "Gemini embedContent returned non-200 status: " + response.getStatusCode());
            }

            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode values = root.path("embedding").path("values");
            if (!values.isArray() || values.size() != EMBEDDING_DIMENSIONS) {
                throw new AiResponseException("AI_EMBEDDING_DIMENSION_MISMATCH",
                        "Expected " + EMBEDDING_DIMENSIONS + " embedding dimensions, got " + values.size());
            }
            List<Double> vector = new ArrayList<>(EMBEDDING_DIMENSIONS);
            for (JsonNode val : values) {
                vector.add(val.asDouble());
            }
            return vector;
        } catch (AiResponseException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to generate Gemini embedding: {}", e.getMessage());
            throw new AiResponseException("AI_EMBEDDING_ERROR", "Error calling Gemini embedContent: " + e.getMessage(), e);
        }
    }

    public List<List<Double>> embedBatch(List<String> texts, String taskType) {
        if (texts == null || texts.isEmpty()) {
            return Collections.emptyList();
        }
        if (apiKey.isEmpty()) {
            throw new AiResponseException("AI_KEY_MISSING", "Gemini API key is not configured on this server.");
        }

        String url = String.format("%s/%s:batchEmbedContents?key=%s", apiBaseUrl, embeddingModel, apiKey);
        try {
            List<Map<String, Object>> requests = new ArrayList<>(texts.size());
            for (String text : texts) {
                Map<String, Object> req = new HashMap<>();
                req.put("model", "models/" + embeddingModel);
                req.put("content", Map.of("parts", List.of(Map.of("text", text))));
                req.put("outputDimensionality", EMBEDDING_DIMENSIONS);
                if (taskType != null && !taskType.isBlank()) {
                    req.put("taskType", taskType);
                }
                requests.add(req);
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            ResponseEntity<String> response = restTemplate.postForEntity(
                    url,
                    new HttpEntity<>(Map.of("requests", requests), headers),
                    String.class
            );
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new AiResponseException("AI_EMBEDDING_ERROR", "Gemini batchEmbedContents returned non-200 status: " + response.getStatusCode());
            }

            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode embeddingsNode = root.path("embeddings");
            if (!embeddingsNode.isArray() || embeddingsNode.size() != texts.size()) {
                throw new AiResponseException("AI_EMBEDDING_ERROR", "Batch embedding response count mismatch.");
            }

            List<List<Double>> result = new ArrayList<>(texts.size());
            for (JsonNode embNode : embeddingsNode) {
                JsonNode values = embNode.path("values");
                if (!values.isArray() || values.size() != EMBEDDING_DIMENSIONS) {
                    throw new AiResponseException("AI_EMBEDDING_DIMENSION_MISMATCH",
                            "Expected " + EMBEDDING_DIMENSIONS + " embedding dimensions, got " + values.size());
                }
                List<Double> vector = new ArrayList<>(EMBEDDING_DIMENSIONS);
                for (JsonNode val : values) {
                    vector.add(val.asDouble());
                }
                result.add(vector);
            }
            return result;
        } catch (AiResponseException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to generate batch Gemini embeddings: {}", e.getMessage());
            throw new AiResponseException("AI_EMBEDDING_ERROR", "Error calling Gemini batchEmbedContents: " + e.getMessage(), e);
        }
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }
}
