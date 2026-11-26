package com.hivecortex.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.ai.exception.AiResponseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.function.Predicate;

/**
 * Generic service that requests structured JSON from Gemini, parses it into target type T,
 * validates against schema/rules, and retries once upon receiving malformed output.
 */
@Service
public class StructuredOutputService {

    private static final Logger log = LoggerFactory.getLogger(StructuredOutputService.class);

    private final GeminiClient geminiClient;
    private final ObjectMapper objectMapper;

    public StructuredOutputService(GeminiClient geminiClient) {
        this.geminiClient = geminiClient;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Executes prompt, parses JSON response into clazz, validates via validator predicate.
     * Retries once on parse error or validation failure with refined instruction.
     */
    public <T> T execute(
            String systemInstruction,
            String userPrompt,
            Class<T> clazz,
            Predicate<T> validator
    ) {
        // Attempt 1
        try {
            String rawJson = geminiClient.generateJson(systemInstruction, userPrompt);
            T parsed = parseAndValidate(rawJson, clazz, validator);
            return parsed;
        } catch (Exception firstAttemptEx) {
            log.warn("First attempt structured output failed: {}. Retrying once with error feedback...", firstAttemptEx.getMessage());

            // Attempt 2 (Retry with error feedback)
            try {
                String retryPrompt = userPrompt + "\n\nCRITICAL FIX: Your previous response failed with error: "
                        + firstAttemptEx.getMessage()
                        + ". Output MUST strictly conform to the exact required JSON schema and nothing else.";

                String retryJson = geminiClient.generateJson(systemInstruction, retryPrompt);
                T retryParsed = parseAndValidate(retryJson, clazz, validator);
                log.info("Retry attempt for structured output succeeded.");
                return retryParsed;
            } catch (Exception retryEx) {
                log.error("Retry attempt for structured output failed: {}", retryEx.getMessage());
                throw new AiResponseException(
                        "AI_STRUCTURED_OUTPUT_FAILED",
                        "AI generated response did not conform to the expected format. Please try again."
                );
            }
        }
    }

    private <T> T parseAndValidate(String json, Class<T> clazz, Predicate<T> validator) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("Empty response from AI client");
        }

        // Clean any accidental markdown code fences (e.g. ```json ... ```)
        String cleaned = json.trim();
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        cleaned = cleaned.trim();

        try {
            T obj = objectMapper.readValue(cleaned, clazz);
            if (validator != null && !validator.test(obj)) {
                throw new IllegalArgumentException("Structured JSON failed semantic schema validation predicate");
            }
            return obj;
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to deserialize JSON into " + clazz.getSimpleName() + ": " + e.getMessage(), e);
        }
    }
}
