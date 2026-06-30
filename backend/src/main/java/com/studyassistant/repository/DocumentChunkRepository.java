package com.studyassistant.repository;

import com.studyassistant.entity.DocumentChunk;
import com.studyassistant.entity.UploadedDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, Long> {
    List<DocumentChunk> findByDocumentOrderByChunkIndexAsc(UploadedDocument document);
    void deleteByDocument(UploadedDocument document);
}
