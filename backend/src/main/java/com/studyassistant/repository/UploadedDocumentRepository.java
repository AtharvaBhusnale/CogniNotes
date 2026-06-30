package com.studyassistant.repository;

import com.studyassistant.entity.UploadedDocument;
import com.studyassistant.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UploadedDocumentRepository extends JpaRepository<UploadedDocument, Long> {
    Page<UploadedDocument> findByOwnerAndDeletedFalse(User owner, Pageable pageable);
    Optional<UploadedDocument> findByIdAndOwnerAndDeletedFalse(Long id, User owner);
    long countByOwnerAndDeletedFalse(User owner);
}
