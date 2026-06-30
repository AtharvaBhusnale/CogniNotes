package com.studyassistant.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "analytics")
public class Analytics extends BaseEntity {
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    private User owner;

    private int documentsUploaded;
    private int quizzesTaken;
    private double averageQuizScore;
    private int studyStreakDays;
    private int totalMinutesStudied;
}
