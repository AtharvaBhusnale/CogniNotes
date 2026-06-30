package com.studyassistant.ai;

import com.studyassistant.entity.DocumentChunk;
import com.studyassistant.entity.DocumentStatus;
import com.studyassistant.entity.DocumentType;
import com.studyassistant.entity.UploadedDocument;
import com.studyassistant.exception.BadRequestException;
import com.studyassistant.rag.TextChunker;
import com.studyassistant.repository.DocumentChunkRepository;
import com.studyassistant.repository.UploadedDocumentRepository;
import com.studyassistant.util.PdfTextExtractor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.util.Base64;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DocumentProcessingAgent {
    private final PdfTextExtractor pdfTextExtractor;
    private final TextChunker textChunker;
    private final AiClient aiClient;
    private final UploadedDocumentRepository documentRepository;
    private final DocumentChunkRepository chunkRepository;

    @Transactional
    public UploadedDocument process(UploadedDocument document, Path storedPath) {
        try {
            log.info("Starting document processing for: {}", document.getOriginalFileName());
            document.setStatus(DocumentStatus.PROCESSING);
            documentRepository.save(document);

            String text = clean(extractStudyText(document, storedPath));
            log.debug("Extracted text length: {} chars, word count: {}", text.length(), text.split("\\s+").length);

            if (text.length() < 80 || text.split("\\s+").length < 12) {
                String msg = "Could not extract enough readable study text. Use a clearer PDF/image or configure a vision-capable AI model for image uploads.";
                log.warn("Insufficient extracted text: {} chars, {} words", text.length(), text.split("\\s+").length);
                throw new BadRequestException(msg);
            }
            document.setExtractedText(text);
            chunkRepository.deleteByDocument(document);

            List<String> chunks = textChunker.chunk(document.getExtractedText(), 1400, 180);
            log.info("Created {} chunks for processing", chunks.size());

            for (int i = 0; i < chunks.size(); i++) {
                DocumentChunk chunk = new DocumentChunk();
                chunk.setDocument(document);
                chunk.setChunkIndex(i);
                chunk.setContent(chunks.get(i));
                chunk.setEmbedding(aiClient.embed(chunks.get(i)));
                chunkRepository.save(chunk);
            }

            document.setStatus(DocumentStatus.READY);
            log.info("Successfully processed document: {}", document.getOriginalFileName());
            return documentRepository.save(document);
        } catch (Exception ex) {
            log.error("Error processing document: {}", document.getOriginalFileName(), ex);
            document.setStatus(DocumentStatus.FAILED);
            documentRepository.save(document);
            if (ex instanceof BadRequestException badRequestException) {
                throw badRequestException;
            }
            throw new IllegalStateException("Document processing failed: " + ex.getMessage(), ex);
        }
    }

    @Transactional
    public void deleteChunks(UploadedDocument document) {
        chunkRepository.deleteByDocument(document);
    }

    private String clean(String text) {
        return text == null ? "" : text.replaceAll("[\\t\\x0B\\f\\r]+", " ").replaceAll("\\n{3,}", "\n\n").trim();
    }

    private String extractStudyText(UploadedDocument document, Path storedPath) throws Exception {
        if (document.getType() == DocumentType.IMAGE) {
            String encoded = Base64.getEncoder().encodeToString(java.nio.file.Files.readAllBytes(storedPath));
            return aiClient.describeImage(
                    "You are an OCR and study-material extraction engine. Read handwritten or printed study images carefully. Return only the visible educational content as clean markdown-ready source text. Preserve key terms, definitions, formulas, lists, arrows, flow diagrams, labels, and relationships. Do not return generic advice. Do not mention API configuration. Do not invent content that is not visible.",
                    "Transcribe and structure this image so another AI can generate notes, quizzes, flashcards, and chat answers from the actual page content.",
                    document.getContentType(),
                    encoded);
        }
        return pdfTextExtractor.extract(storedPath);
    }
}
