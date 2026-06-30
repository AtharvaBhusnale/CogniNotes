package com.studyassistant.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.studyassistant.entity.Flashcard;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class FlashcardAgent {
    private final AiClient aiClient;
    private final ObjectMapper objectMapper;

    public FlashcardAgent(AiClient aiClient, ObjectMapper objectMapper) {
        this.aiClient = aiClient;
        this.objectMapper = objectMapper;
    }

    public List<Flashcard> generate(String text, int count, String mode) {
        String source = text == null ? "" : text;
        if (source.length() > 16000) {
            source = source.substring(0, 16000);
        }

        String normalizedMode = normalizeMode(mode);
        boolean detailed = "DETAILED".equals(normalizedMode);
        String response = aiClient.chat(
                systemPrompt(detailed),
                "Create " + count + " " + normalizedMode.toLowerCase() + " flashcards from this study material:\n\n" + source
        );

        try {
            List<Flashcard> parsed = parseCards(response, count);
            if (!parsed.isEmpty()) {
                return parsed;
            }
        } catch (Exception ex) {
            log.warn("Could not parse AI flashcard JSON, using deterministic fallback: {}", ex.getMessage());
        }

        return fallbackCards(source, count, detailed);
    }

    private String systemPrompt(boolean detailed) {
        if (detailed) {
            return """
                    You create detailed study-question flashcards from uploaded study material.
                    Return only valid JSON, with no markdown fences or commentary.
                    The JSON must be an array of objects with:
                    front: a complete exam-style question under 240 characters
                    back: a detailed answer under 700 characters with the key reasoning, examples, or relationships
                    Make every card specific to the source material.
                    """;
        }

        return """
                You create brief recall flashcards from uploaded study material.
                Return only valid JSON, with no markdown fences or commentary.
                The JSON must be an array of objects with:
                front: a short question, key term, or prompt under 140 characters
                back: a concise answer or definition under 320 characters
                Make every card specific to the source material.
                """;
    }

    private List<Flashcard> parseCards(String response, int count) throws Exception {
        String json = extractJson(response);
        List<Map<String, Object>> items = objectMapper.readValue(json, new TypeReference<>() {});
        List<Flashcard> cards = new ArrayList<>();

        for (Map<String, Object> item : items) {
            String front = asText(item.get("front"));
            String back = asText(item.get("back"));
            if (front.isBlank() || back.isBlank() || front.equalsIgnoreCase(back)) {
                continue;
            }

            Flashcard card = new Flashcard();
            card.setFront(limit(front, 1000));
            card.setBack(limit(back, 1500));
            cards.add(card);

            if (cards.size() == count) {
                break;
            }
        }

        return cards;
    }

    private List<Flashcard> fallbackCards(String source, int count, boolean detailed) {
        List<String> concepts = source.lines()
                .map(line -> line.replaceFirst("^[-*#\\d.)\\s]+", "").trim())
                .filter(line -> line.length() >= 18)
                .distinct()
                .limit(count)
                .toList();

        if (concepts.isEmpty()) {
            concepts = List.of("Review the uploaded material and identify its main concept.");
        }

        List<Flashcard> cards = new ArrayList<>();
        for (String concept : concepts) {
            Flashcard card = new Flashcard();
            if (detailed) {
                card.setFront("Explain this concept and why it matters in the material.");
                card.setBack(limit(concept, 1500));
            } else {
                card.setFront("Key point?");
                card.setBack(limit(concept, 1500));
            }
            cards.add(card);
        }
        return cards;
    }

    private String normalizeMode(String mode) {
        if (mode != null && mode.equalsIgnoreCase("DETAILED")) {
            return "DETAILED";
        }
        return "BRIEF";
    }

    private String extractJson(String response) {
        String value = response == null ? "" : response.trim();
        if (value.startsWith("```")) {
            value = value.replaceFirst("^```(?:json)?\\s*", "").replaceFirst("\\s*```$", "").trim();
        }
        int start = value.indexOf('[');
        int end = value.lastIndexOf(']');
        if (start >= 0 && end > start) {
            return value.substring(start, end + 1);
        }
        return value;
    }

    private String asText(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private String limit(String value, int maxLength) {
        String trimmed = value == null ? "" : value.trim();
        return trimmed.length() > maxLength ? trimmed.substring(0, maxLength) : trimmed;
    }
}
