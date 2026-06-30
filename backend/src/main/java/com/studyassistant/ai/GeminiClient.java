package com.studyassistant.ai;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Stream;

@Slf4j
@Component
@RequiredArgsConstructor
public class GeminiClient implements AiClient {
    private final WebClient.Builder webClientBuilder;

    @Value("${app.ai.gemini-api-key}")
    private String apiKey;
    @Value("${app.ai.gemini-chat-model:gemini-2.5-flash}")
    private String chatModel;

    public boolean hasApiKey() {
        return apiKey != null && !apiKey.isBlank();
    }

    @Override
    public String chat(String systemPrompt, String userPrompt) {
        try {
            log.debug("Calling Gemini API for text generation");
            String combinedPrompt = systemPrompt + "\n\n" + userPrompt;
            return callGemini(combinedPrompt, null);
        } catch (Exception ex) {
            log.error("Failed to call Gemini API", ex);
            throw new IllegalStateException("Gemini API error: " + ex.getMessage(), ex);
        }
    }

    @Override
    public String describeImage(String systemPrompt, String userPrompt, String mimeType, String base64Image) {
        String combinedPrompt = systemPrompt + "\n\n" + userPrompt;
        RuntimeException lastFailure = null;

        for (String model : imageModelCandidates()) {
            try {
                log.debug("Processing image with Gemini vision model: {}", model);
                return callGemini(model, combinedPrompt, Map.of(
                        "mimeType", mimeType,
                        "data", base64Image));
            } catch (RuntimeException ex) {
                log.warn("Gemini image processing failed with {}: {}", model, ex.getMessage());
                lastFailure = ex;
            }
        }

        throw new IllegalStateException(
                "Gemini image processing failed for all configured vision models. Check GEMINI_API_KEY and GEMINI_CHAT_MODEL.",
                lastFailure);
    }

    private String callGemini(String prompt, Map<String, String> imageData) {
        return callGemini(chatModel, prompt, imageData);
    }

    private String callGemini(String modelName, String prompt, Map<String, String> imageData) {
        Map<String, Object> requestBody = buildRequestBody(prompt, imageData);

        try {
            Map<?, ?> response = webClientBuilder.baseUrl("https://generativelanguage.googleapis.com").build()
                    .post()
                    .uri("/v1beta/models/" + modelName + ":generateContent")
                    .header("x-goog-api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response == null) {
                throw new IllegalStateException("Gemini returned an empty response");
            }

            return extractGeminiContent(response);
        } catch (WebClientResponseException ex) {
            log.error("Gemini API error ({}): {}", ex.getStatusCode(), ex.getResponseBodyAsString());
            throw new IllegalStateException(
                    "Gemini error: " + ex.getStatusCode() + " - " + ex.getResponseBodyAsString(), ex);
        }
    }

    private Map<String, Object> buildRequestBody(String prompt, Map<String, String> imageData) {
        Map<String, Object> body = new LinkedHashMap<>();

        List<Map<String, Object>> contents = new ArrayList<>();
        Map<String, Object> content = new LinkedHashMap<>();
        content.put("role", "user");

        List<Map<String, Object>> parts = new ArrayList<>();

        // Add text
        Map<String, Object> textPart = new LinkedHashMap<>();
        textPart.put("text", prompt);
        parts.add(textPart);

        // Add image if provided
        if (imageData != null) {
            Map<String, Object> imagePart = new LinkedHashMap<>();
            Map<String, Object> inlineData = new LinkedHashMap<>();
            inlineData.put("mime_type", imageData.get("mimeType"));
            inlineData.put("data", imageData.get("data"));
            imagePart.put("inline_data", inlineData);
            parts.add(imagePart);
        }

        content.put("parts", parts);
        contents.add(content);
        body.put("contents", contents);

        Map<String, Object> generationConfig = new LinkedHashMap<>();
        generationConfig.put("temperature", 0.2);
        generationConfig.put("maxOutputTokens", 2048);
        body.put("generationConfig", generationConfig);

        return body;
    }

    private String extractGeminiContent(Map<?, ?> response) {
        List<?> candidates = (List<?>) response.get("candidates");
        if (candidates == null || candidates.isEmpty()) {
            throw new IllegalStateException("No candidates in Gemini response");
        }

        Map<?, ?> candidate = (Map<?, ?>) candidates.get(0);
        Map<?, ?> content = (Map<?, ?>) candidate.get("content");
        List<?> parts = (List<?>) content.get("parts");

        if (parts == null || parts.isEmpty()) {
            throw new IllegalStateException("No parts in Gemini response");
        }

        Map<?, ?> part = (Map<?, ?>) parts.get(0);
        return String.valueOf(part.get("text"));
    }

    private List<String> imageModelCandidates() {
        return Stream.of(chatModel, "gemini-2.5-flash", "gemini-2.0-flash")
                .filter(model -> model != null && !model.isBlank())
                .distinct()
                .toList();
    }

    @Override
    public List<Double> embed(String input) {
        // Deterministic local embedding (Gemini doesn't provide embeddings in free
        // tier)
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(input.getBytes(StandardCharsets.UTF_8));
            List<Double> vector = new ArrayList<>();
            for (int i = 0; i < 64; i++) {
                int value = digest[i % digest.length] & 0xff;
                vector.add((value / 255.0) * 2 - 1);
            }
            return vector;
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to generate embedding", ex);
        }
    }
}
