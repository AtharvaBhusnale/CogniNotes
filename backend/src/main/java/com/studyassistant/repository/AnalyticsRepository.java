package com.studyassistant.repository;

import com.studyassistant.entity.Analytics;
import com.studyassistant.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AnalyticsRepository extends JpaRepository<Analytics, Long> {
    Optional<Analytics> findByOwner(User owner);
}
