package com.studyassistant.repository;

import com.studyassistant.entity.ChatHistory;
import com.studyassistant.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatHistoryRepository extends JpaRepository<ChatHistory, Long> {
    List<ChatHistory> findTop20ByOwnerOrderByCreatedAtDesc(User owner);
}
