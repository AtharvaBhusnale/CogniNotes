package com.studyassistant.repository;

import com.studyassistant.entity.Quiz;
import com.studyassistant.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findTop10ByOwnerAndDeletedFalseOrderByCreatedAtDesc(User owner);
    long countByOwnerAndDeletedFalse(User owner);
}
