package com.studyassistant.entity;

import jakarta.persistence.CollectionTable;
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
@Table(name = "questions")
public class Question extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Quiz quiz;

    @Column(nullable = false, length = 1000)
    private String prompt;

    @ElementCollection
    @CollectionTable(name = "question_options")
    @Column(name = "option_text", length = 1000)
    private List<String> options = new ArrayList<>();

    @Column(nullable = false)
    private String correctAnswer;

    @Column(length = 1200)
    private String explanation;
}
