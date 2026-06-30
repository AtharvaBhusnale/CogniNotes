package com.studyassistant.repository;

import com.studyassistant.entity.StudySession;
import com.studyassistant.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudySessionRepository extends JpaRepository<StudySession, Long> {
    @Query("select coalesce(sum(s.minutesSpent), 0) from StudySession s where s.owner = :owner")
    int totalMinutes(@Param("owner") User owner);
}
