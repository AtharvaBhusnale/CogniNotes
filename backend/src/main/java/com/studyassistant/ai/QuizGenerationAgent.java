package com.studyassistant.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.studyassistant.entity.Question;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class QuizGenerationAgent {
    private final AiClient aiClient;
    private final ObjectMapper objectMapper;

    public QuizGenerationAgent(AiClient aiClient, ObjectMapper objectMapper) {
        this.aiClient = aiClient;
        this.objectMapper = objectMapper;
    }

    public List<Question> generate(String text, String difficulty, int count) {
        String source = text == null ? "" : text;
        if (source.length() > 16000) {
            source = source.substring(0, 16000);
        }

        String response = aiClient.chat(
                """
                You create multiple-choice quizzes from study material.
                Return only valid JSON, with no markdown fences or commentary.
                The JSON must be an array of objects with these fields:
                prompt: string
                options: array of exactly 4 strings
                correctAnswer: one exact string from options
                explanation: short string explaining why the answer is correct
                """,
                "Create " + count + " " + difficulty + " MCQs from this study material:\n\n" + source
        );

        try {
            List<Question> questions = parseQuestions(response, count);
            if (!questions.isEmpty()) {
                return questions;
            }
        } catch (Exception ex) {
            log.warn("Could not parse AI quiz JSON, using deterministic fallback: {}", ex.getMessage());
        }

        return fallbackQuestions(source, difficulty, count);
    }

    private List<Question> parseQuestions(String response, int count) throws Exception {
        String json = extractJson(response);
        List<Map<String, Object>> items = objectMapper.readValue(json, new TypeReference<>() {});
        List<Question> questions = new ArrayList<>();

        for (Map<String, Object> item : items) {
            String prompt = asText(item.get("prompt"));
            List<String> options = asStringList(item.get("options"));
            String correctAnswer = asText(item.get("correctAnswer"));
            String explanation = asText(item.get("explanation"));

            if (prompt.isBlank() || options.size() != 4 || !options.contains(correctAnswer)) {
                continue;
            }

            Question question = new Question();
            question.setPrompt(limit(prompt, 1000));
            question.setOptions(options.stream().map(option -> limit(option, 1000)).toList());
            question.setCorrectAnswer(limit(correctAnswer, 255));
            question.setExplanation(limit(explanation, 1200));
            questions.add(question);

            if (questions.size() == count) {
                break;
            }
        }

        return questions;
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

    private List<String> asStringList(Object value) {
        if (!(value instanceof List<?> values)) {
            return List.of();
        }
        return values.stream().map(this::asText).filter(option -> !option.isBlank()).limit(4).toList();
    }

    private List<Question> fallbackQuestions(String source, String difficulty, int count) {
        List<String> concepts = source.lines()
                .map(line -> line.replaceFirst("^[-*\\d.)\\s]+", "").trim())
                .filter(line -> line.length() >= 20)
                .limit(Math.max(count, 5))
                .toList();

        if (concepts.isEmpty()) {
            concepts = List.of("the uploaded study material", "the main concept", "the diagram", "the summary");
        }

        List<Question> questions = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String concept = concepts.get(i % concepts.size());
            Question question = new Question();
            question.setPrompt("According to the material, what is the key idea in this statement: " + limit(concept, 220) + "?");
            question.setOptions(List.of(
                    limit(concept, 180),
                    "It is unrelated to the study topic",
                    "It only describes file metadata",
                    "It is only a formatting instruction"
            ));
            question.setCorrectAnswer(limit(concept, 180));
            question.setExplanation("This answer is taken directly from the uploaded material and matches the " + difficulty.toLowerCase() + " quiz context.");
            questions.add(question);
        }
        return questions;
    }

    private String limit(String value, int maxLength) {
        String text = value == null ? "" : value.trim();
        return text.length() <= maxLength ? text : text.substring(0, maxLength);
    }
}
