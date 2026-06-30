package com.studyassistant.ai;

import com.studyassistant.entity.DocumentChunk;
import com.studyassistant.entity.UploadedDocument;
import com.studyassistant.rag.RagRetrievalAgent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class StudyAgentOrchestrator {
    private final SummarizationAgent summarizationAgent;
    private final RagRetrievalAgent ragRetrievalAgent;
    private final AnswerGenerationAgent answerGenerationAgent;

    public String generateNotes(UploadedDocument document) {
        return summarizationAgent.summarize(document.getExtractedText());
    }

    public RagAnswer answerQuestion(UploadedDocument document, String question) {
        List<DocumentChunk> chunks = ragRetrievalAgent.retrieve(document, question);
        String answer = answerGenerationAgent.answer(question, chunks);
        List<String> citations = chunks.stream().map(chunk -> "chunk-" + chunk.getChunkIndex()).toList();
        return new RagAnswer(answer, citations);
    }

    public record RagAnswer(String answer, List<String> citations) {}
}
