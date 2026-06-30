package com.studyassistant.rag;

import com.studyassistant.ai.AiClient;
import com.studyassistant.entity.DocumentChunk;
import com.studyassistant.entity.UploadedDocument;
import com.studyassistant.repository.DocumentChunkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
@RequiredArgsConstructor
public class RagRetrievalAgent {
    private final DocumentChunkRepository chunkRepository;
    private final AiClient aiClient;
    private final VectorMath vectorMath;

    @Value("${app.ai.max-context-chunks}")
    private int maxContextChunks;

    public List<DocumentChunk> retrieve(UploadedDocument document, String question) {
        List<Double> queryEmbedding = aiClient.embed(question);
        return chunkRepository.findByDocumentOrderByChunkIndexAsc(document).stream()
                .sorted(Comparator.comparingDouble((DocumentChunk chunk) ->
                        vectorMath.cosine(queryEmbedding, chunk.getEmbedding())).reversed())
                .limit(maxContextChunks)
                .toList();
    }
}
