package com.studyassistant.entity;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "document_chunks")
public class DocumentChunk extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private UploadedDocument document;

    @Column(nullable = false)
    private int chunkIndex;

    @Column(nullable = false, length = 4000)
    private String content;

    @ElementCollection
    private List<Double> embedding = new ArrayList<>();
}
