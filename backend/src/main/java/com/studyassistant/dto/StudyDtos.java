package com.studyassistant.dto;

import com.studyassistant.entity.DocumentStatus;
import com.studyassistant.entity.DocumentType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public final class StudyDtos {
    private StudyDtos() {}

    public record DocumentResponse(Long id, String fileName, DocumentStatus status, Long sizeBytes, Instant createdAt, DocumentType type, String category) {}
    public record NotesResponse(Long documentId, String title, String notes) {}
    public record GenerateQuizRequest(@NotNull Long documentId, @NotBlank String difficulty, @Min(3) @Max(20) int questionCount) {}
    public record QuestionResponse(String prompt, List<String> options, String correctAnswer, String explanation) {}
    public record QuizResponse(Long id, String title, String difficulty, List<QuestionResponse> questions) {}
    public record GenerateFlashcardsRequest(@NotNull Long documentId, String mode) {}
    public record FlashcardResponse(Long id, String front, String back) {}
    public record ChatRequest(@NotNull Long documentId, @NotBlank String question) {}
    public record ChatResponse(String answer, List<String> citations) {}
    public record AnalyticsResponse(long documentsUploaded, long quizzesCreated, int totalMinutesStudied, double averageScore, int studyStreakDays) {}
}
