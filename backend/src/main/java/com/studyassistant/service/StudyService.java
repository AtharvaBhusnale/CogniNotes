package com.studyassistant.service;

import com.studyassistant.dto.StudyDtos.*;
import com.studyassistant.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface StudyService {
    List<DocumentResponse> upload(MultipartFile[] files, String category, User user);
    Page<DocumentResponse> documents(User user, Pageable pageable);
    void deleteDocument(Long documentId, User user);
    NotesResponse generateNotes(Long documentId, User user);
    QuizResponse generateQuiz(GenerateQuizRequest request, User user);
    List<FlashcardResponse> generateFlashcards(Long documentId, String mode, User user);
    ChatResponse chat(ChatRequest request, User user);
    AnalyticsResponse analytics(User user);
}
