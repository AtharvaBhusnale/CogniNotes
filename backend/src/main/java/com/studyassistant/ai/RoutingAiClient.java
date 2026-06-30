package com.studyassistant.ai;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Primary
@RequiredArgsConstructor
public class RoutingAiClient implements AiClient {
    private final GeminiClient geminiClient;
    private final OpenAiCompatibleClient openAiClient;

    @Value("${app.ai.provider}")
    private String provider;

    private AiClient getChatClient() {
        if ("openai".equalsIgnoreCase(provider) || "groq".equalsIgnoreCase(provider) || "mock".equalsIgnoreCase(provider)) {
            return openAiClient;
        }
        return geminiClient;
    }

    @Override
    public String chat(String systemPrompt, String userPrompt) {
        return getChatClient().chat(systemPrompt, userPrompt);
    }

    @Override
    public String describeImage(String systemPrompt, String userPrompt, String mimeType, String base64Image) {
        // Automatically route image processing to Gemini if available and the primary provider is groq/openai
        if (("groq".equalsIgnoreCase(provider) || "openai".equalsIgnoreCase(provider)) && geminiClient.hasApiKey()) {
            log.info("Using Gemini Client for Vision/Image analysis instead of {}", provider);
            return geminiClient.describeImage(systemPrompt, userPrompt, mimeType, base64Image);
        }
        return getChatClient().describeImage(systemPrompt, userPrompt, mimeType, base64Image);
    }

    @Override
    public List<Double> embed(String input) {
        return getChatClient().embed(input);
    }
}
