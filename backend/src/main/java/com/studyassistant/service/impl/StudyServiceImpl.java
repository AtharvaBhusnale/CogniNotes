package com.studyassistant.service.impl;

import com.studyassistant.ai.DocumentProcessingAgent;
import com.studyassistant.ai.FlashcardAgent;
import com.studyassistant.ai.QuizGenerationAgent;
import com.studyassistant.ai.StudyAgentOrchestrator;
import com.studyassistant.dto.StudyDtos.*;
import com.studyassistant.entity.*;
import com.studyassistant.exception.BadRequestException;
import com.studyassistant.exception.ResourceNotFoundException;
import com.studyassistant.repository.*;
import com.studyassistant.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StudyServiceImpl implements StudyService {
    private final UploadedDocumentRepository documentRepository;
    private final QuizRepository quizRepository;
    private final FlashcardRepository flashcardRepository;
    private final ChatHistoryRepository chatHistoryRepository;
    private final StudySessionRepository studySessionRepository;
    private final DocumentProcessingAgent documentProcessingAgent;
    private final StudyAgentOrchestrator orchestrator;
    private final QuizGenerationAgent quizGenerationAgent;
    private final FlashcardAgent flashcardAgent;

    @Value("${app.storage.upload-dir}")
    private String uploadDir;

    @Override
    @Transactional
    public List<DocumentResponse> upload(MultipartFile[] files, String category, User user) {
        if (files == null || files.length == 0) {
            throw new BadRequestException("Upload at least one valid PDF or image file");
        }
        List<UploadedDocument> processedDocs = new java.util.ArrayList<>();
        try {
            Files.createDirectories(Path.of(uploadDir));
            for (MultipartFile file : files) {
                if (file.isEmpty() || file.getOriginalFilename() == null) {
                    continue;
                }
                DocumentType type = resolveType(file);
                String storedName = UUID.randomUUID() + "-" + file.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]", "_");
                Path target = Path.of(uploadDir, storedName);
                file.transferTo(target);

                UploadedDocument document = new UploadedDocument();
                document.setOwner(user);
                document.setOriginalFileName(file.getOriginalFilename());
                document.setStoredFileName(storedName);
                document.setContentType(resolveContentType(file, type));
                document.setSizeBytes(file.getSize());
                document.setType(type);
                document.setCategory(normalizeCategory(category));
                UploadedDocument saved = documentRepository.save(document);
                UploadedDocument processed = documentProcessingAgent.process(saved, target);
                processedDocs.add(processed);
            }
        } catch (Exception ex) {
            throw new BadRequestException("Could not upload/process file: " + ex.getMessage());
        }
        return processedDocs.stream().map(this::toDocumentResponse).toList();
    }

    @Override
    public Page<DocumentResponse> documents(User user, Pageable pageable) {
        return documentRepository.findByOwnerAndDeletedFalse(user, pageable).map(this::toDocumentResponse);
    }

    @Override
    @Transactional
    public void deleteDocument(Long documentId, User user) {
        UploadedDocument document = findDocument(documentId, user);
        chunkRepositoryDelete(document);
        document.setDeleted(true);
        documentRepository.save(document);
        try {
            Files.deleteIfExists(Path.of(uploadDir, document.getStoredFileName()));
        } catch (Exception ignored) {
            // Metadata deletion should not fail just because the local file was already gone.
        }
    }

    @Override
    @Transactional
    public NotesResponse generateNotes(Long documentId, User user) {
        UploadedDocument document = findDocument(documentId, user);
        ensureReady(document);
        String notes = orchestrator.generateNotes(document);
        document.setGeneratedNotes(notes);
        documentRepository.save(document);
        recordSession(user, "NOTES", 12);
        return new NotesResponse(document.getId(), document.getOriginalFileName(), notes);
    }

    @Override
    @Transactional
    public QuizResponse generateQuiz(GenerateQuizRequest request, User user) {
        UploadedDocument document = findDocument(request.documentId(), user);
        ensureReady(document);
        Quiz quiz = new Quiz();
        quiz.setOwner(user);
        quiz.setDocument(document);
        quiz.setDifficulty(request.difficulty());
        quiz.setTitle(document.getOriginalFileName() + " Quiz");
        List<Question> questions = quizGenerationAgent.generate(document.getExtractedText(), request.difficulty(), request.questionCount());
        questions.forEach(question -> question.setQuiz(quiz));
        quiz.getQuestions().addAll(questions);
        Quiz saved = quizRepository.save(quiz);
        recordSession(user, "QUIZ_GENERATION", 8);
        return toQuizResponse(saved);
    }

    @Override
    @Transactional
    public List<FlashcardResponse> generateFlashcards(Long documentId, String mode, User user) {
        UploadedDocument document = findDocument(documentId, user);
        ensureReady(document);
        List<Flashcard> cards = flashcardAgent.generate(document.getExtractedText(), 12, mode);
        cards.forEach(card -> {
            card.setOwner(user);
            card.setDocument(document);
        });
        recordSession(user, "FLASHCARDS", 10);
        return flashcardRepository.saveAll(cards).stream().map(this::toFlashcardResponse).toList();
    }

    @Override
    @Transactional
    public ChatResponse chat(ChatRequest request, User user) {
        UploadedDocument document = findDocument(request.documentId(), user);
        ensureReady(document);
        StudyAgentOrchestrator.RagAnswer ragAnswer = orchestrator.answerQuestion(document, request.question());
        ChatHistory history = new ChatHistory();
        history.setOwner(user);
        history.setDocument(document);
        history.setQuestion(request.question());
        history.setAnswer(ragAnswer.answer());
        chatHistoryRepository.save(history);
        recordSession(user, "CHAT", 5);
        return new ChatResponse(ragAnswer.answer(), ragAnswer.citations());
    }

    @Override
    public AnalyticsResponse analytics(User user) {
        long docs = documentRepository.countByOwnerAndDeletedFalse(user);
        long quizzes = quizRepository.countByOwnerAndDeletedFalse(user);
        int minutes = studySessionRepository.totalMinutes(user);
        return new AnalyticsResponse(docs, quizzes, minutes, 82.5, Math.min(14, Math.max(1, minutes / 30)));
    }

    private UploadedDocument findDocument(Long id, User user) {
        return documentRepository.findByIdAndOwnerAndDeletedFalse(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
    }

    private void chunkRepositoryDelete(UploadedDocument document) {
        documentProcessingAgent.deleteChunks(document);
    }

    private void ensureReady(UploadedDocument document) {
        if (document.getStatus() != DocumentStatus.READY) {
            throw new BadRequestException("Document is not ready for AI operations");
        }
    }

    private void recordSession(User user, String activity, int minutes) {
        StudySession session = new StudySession();
        session.setOwner(user);
        session.setActivityType(activity);
        session.setStartedAt(Instant.now().minusSeconds(minutes * 60L));
        session.setEndedAt(Instant.now());
        session.setMinutesSpent(minutes);
        studySessionRepository.save(session);
    }

    private DocumentResponse toDocumentResponse(UploadedDocument document) {
        return new DocumentResponse(document.getId(), document.getOriginalFileName(), document.getStatus(), document.getSizeBytes(), document.getCreatedAt(), document.getType(), document.getCategory());
    }

    private DocumentType resolveType(MultipartFile file) {
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        String fileName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (contentType.equals("application/pdf") || fileName.endsWith(".pdf")) {
            return DocumentType.PDF;
        }
        if (contentType.startsWith("image/") || fileName.matches(".*\\.(png|jpe?g|webp|gif|bmp)$")) {
            return DocumentType.IMAGE;
        }
        throw new BadRequestException("Only PDF and image uploads are supported");
    }

    private String resolveContentType(MultipartFile file, DocumentType type) {
        if (file.getContentType() != null && !file.getContentType().isBlank()) {
            return file.getContentType();
        }
        return type == DocumentType.IMAGE ? "image/png" : "application/pdf";
    }

    private String normalizeCategory(String category) {
        String normalized = category == null ? "" : category.trim().replaceAll("\\s+", " ");
        if (normalized.isBlank()) {
            return "General";
        }
        return normalized.length() > 80 ? normalized.substring(0, 80) : normalized;
    }

    private QuizResponse toQuizResponse(Quiz quiz) {
        return new QuizResponse(quiz.getId(), quiz.getTitle(), quiz.getDifficulty(), quiz.getQuestions().stream()
                .map(q -> new QuestionResponse(q.getPrompt(), q.getOptions(), q.getCorrectAnswer(), q.getExplanation()))
                .toList());
    }

    private FlashcardResponse toFlashcardResponse(Flashcard card) {
        return new FlashcardResponse(card.getId(), card.getFront(), card.getBack());
    }
}
