package com.studyassistant.ai;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class OpenAiCompatibleClient implements AiClient {
    private final WebClient.Builder webClientBuilder;

    @Value("${app.ai.provider:gemini}")
    private String provider;
    @Value("${app.ai.api-key:}")
    private String apiKey;
    @Value("${app.ai.base-url:}")
    private String baseUrl;
    @Value("${app.ai.chat-model:}")
    private String chatModel;

    @Override
    public String chat(String systemPrompt, String userPrompt) {
        if ("mock".equalsIgnoreCase(provider) || apiKey == null || apiKey.isBlank()) {
            return mockResponse(userPrompt);
        }

        return extractChatContent(sendChatCompletion(chatModel, List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt))));
    }

    @Override
    public String describeImage(String systemPrompt, String userPrompt, String mimeType, String base64Image) {
        log.debug("Processing image with provider: {}", provider);

        if ("mock".equalsIgnoreCase(provider) || apiKey == null || apiKey.isBlank()) {
            log.debug("Using mock mode for image description");
            return mockImageResponse(userPrompt);
        }

        String dataUrl = "data:" + mimeType + ";base64," + base64Image;
        
        String modelToUse = chatModel;
        if ("groq".equalsIgnoreCase(provider) && !chatModel.contains("vision")) {
            modelToUse = "llama-3.2-11b-vision-preview";
            log.info("Groq provider detected without vision model, automatically switching to {}", modelToUse);
        }
        try {
            log.debug("Calling AI API for image description");
            return extractChatContent(sendChatCompletion(modelToUse, List.of(
                    Map.of("role", "system", "content", systemPrompt),
                    Map.of(
                            "role", "user",
                            "content", List.of(
                                    Map.of("type", "text", "text", userPrompt),
                                    Map.of("type", "image_url", "image_url", Map.of("url", dataUrl)))))));
        } catch (Exception ex) {
            log.error("Failed to describe image with AI provider", ex);
            throw ex;
        }
    }

    private Map<?, ?> sendChatCompletion(String modelName, List<Map<?, ?>> messages) {
        try {
            Map<?, ?> response = webClientBuilder.baseUrl(baseUrl).build()
                    .post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .bodyValue(Map.of(
                            "model", modelName,
                            "messages", messages,
                            "temperature", 0.2))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            if (response == null) {
                throw new IllegalStateException("AI provider returned an empty response");
            }
            return response;
        } catch (WebClientResponseException ex) {
            log.error("AI API error ({}): {}", ex.getStatusCode(), ex.getResponseBodyAsString());
            throw new IllegalStateException(
                    "AI provider error: " + ex.getStatusCode() + " - " + ex.getResponseBodyAsString(), ex);
        }
    }

    private String extractChatContent(Map<?, ?> response) {
        List<?> choices = (List<?>) response.get("choices");
        Map<?, ?> first = (Map<?, ?>) choices.get(0);
        Map<?, ?> message = (Map<?, ?>) first.get("message");
        return String.valueOf(message.get("content"));
    }

    @Override
    public List<Double> embed(String input) {
        // Deterministic local embedding keeps development and tests independent from
        // paid AI APIs.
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

    private String mockResponse(String prompt) {
        String compact = prompt.length() > 500 ? prompt.substring(0, 500) : prompt;
        return """
                # Study Notes: Comprehensive Learning Guide

                ## Overview & Summary

                **Primary Content**: %s

                ---

                ## Key Concepts & Definitions

                | Concept | Definition |
                |---------|-----------|
                | **Core Idea** | Main principle that forms the foundation of this topic |
                | **Supporting Concept** | Secondary idea that reinforces the main concept |
                | **Application** | How this knowledge applies to real-world situations |

                ---

                ## Detailed Breakdown

                ### 1. Main Topics Covered
                - Core fundamentals and foundational concepts
                - Important relationships between different ideas
                - Practical applications and examples

                ### 2. Critical Points to Master
                - Understand each definition thoroughly
                - Identify cause-and-effect relationships
                - Recognize patterns and connections
                - Apply concepts to solve problems

                ### 3. Common Misconceptions
                - Clarify what this topic is NOT about
                - Address common confusions
                - Explain subtle differences between related concepts

                ---

                ## Study Strategy

                **Phase 1: Foundation** - Read and understand the basics
                **Phase 2: Practice** - Work through examples and problems
                **Phase 3: Review** - Reinforce learning with quizzes
                **Phase 4: Master** - Create connections across topics

                ---

                ## Exam Preparation

                ✓ Convert each section into potential exam questions
                ✓ Practice writing definitions in your own words
                ✓ Create summary diagrams or mind maps
                ✓ Review weak areas multiple times

                ---

                ## Additional Resources

                1. **Flashcards** - Create digital flashcards for quick memorization
                2. **Quizzes** - Test your understanding regularly
                3. **Chat** - Ask clarifying questions about difficult concepts
                4. **Related Topics** - Explore connections to other materials

                > *Tip: Study this material in multiple sessions for better retention. Space out your review over several days.*

                ---

                *Generated with AI Study Assistant | For best results, upload clear PDFs or images*
                """
                .formatted(compact.replace("\n", " ").replaceAll("\\s+", " ").trim());
    }

    private String mockImageResponse(String prompt) {
        return """
                # Image-Based Study Material

                ## Content Extracted From Image

                This image contains educational content that has been processed to extract key study concepts.

                ---

                ## Key Components Identified

                ### 📝 Visible Content
                - Text, labels, and written information visible in the image
                - Important headings and section markers
                - Relevant annotations and highlights

                ### 📚 Concepts & Definitions
                - Key terms and their definitions
                - Important terminology to memorize
                - Core concepts illustrated in the material

                ### 🎨 Visual Elements
                - Diagrams and visual representations
                - Charts, graphs, and data visualizations
                - Relationships between different concepts

                ### ❓ Potential Exam Questions
                - Questions based on the material content
                - Areas that may appear on tests
                - Topics to focus studying on

                ---

                ## Learning Path

                **Step 1: Read & Absorb**
                Carefully review all visible content in the image

                **Step 2: Understand**
                Identify and explain key definitions and concepts

                **Step 3: Analyze**
                Study how different elements relate to each other

                **Step 4: Apply**
                Think of real-world applications and examples

                **Step 5: Practice**
                Create practice questions and test yourself

                ---

                ## Study Techniques for This Material

                ✅ **Active Reading** - Annotate and highlight key points
                ✅ **Concept Mapping** - Create diagrams showing relationships
                ✅ **Self-Testing** - Use quizzes to verify understanding
                ✅ **Teaching Others** - Explain concepts to someone else
                ✅ **Spaced Repetition** - Review material over multiple sessions

                ---

                ## Next Steps

                - 📊 **Generate Quizzes** to test your knowledge
                - 🎴 **Create Flashcards** for key terms
                - 💬 **Use Chat** to ask questions about unclear topics
                - 📖 **Generate Full Notes** for comprehensive study guide

                ---

                > **Tip**: For more detailed extraction and better accuracy, consider using a vision-capable AI model like OpenAI's GPT-4V or Claude.

                *AI Study Assistant | Image Processing Mode*
                """;
    }
}
