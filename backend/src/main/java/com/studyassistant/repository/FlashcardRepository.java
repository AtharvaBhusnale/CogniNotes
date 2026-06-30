package com.studyassistant.repository;

import com.studyassistant.entity.Flashcard;
import com.studyassistant.entity.UploadedDocument;
import com.studyassistant.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FlashcardRepository extends JpaRepository<Flashcard, Long> {
    List<Flashcard> findByOwnerAndDeletedFalseOrderByCreatedAtDesc(User owner);
    List<Flashcard> findByDocumentAndDeletedFalse(UploadedDocument document);
}
