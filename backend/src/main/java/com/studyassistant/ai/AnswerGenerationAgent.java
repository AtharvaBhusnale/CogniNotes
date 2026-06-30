package com.studyassistant.ai;

import com.studyassistant.entity.DocumentChunk;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class AnswerGenerationAgent {
    private final AiClient aiClient;

    public AnswerGenerationAgent(AiClient aiClient) {
        this.aiClient = aiClient;
    }

    public String answer(String question, List<DocumentChunk> contextChunks) {
        String context = contextChunks.stream()
                .map(chunk -> "[Chunk " + chunk.getChunkIndex() + "] " + chunk.getContent())
                .collect(Collectors.joining("\n\n"));
        return aiClient.chat(
                "You answer only from provided context. If context is insufficient, say what is missing.",
                "Question: " + question + "\n\nContext:\n" + context
        );
    }
}
