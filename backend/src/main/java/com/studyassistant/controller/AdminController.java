package com.studyassistant.controller;

import com.studyassistant.dto.ApiResponse;
import com.studyassistant.repository.QuizRepository;
import com.studyassistant.repository.UploadedDocumentRepository;
import com.studyassistant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final UserRepository userRepository;
    private final UploadedDocumentRepository documentRepository;
    private final QuizRepository quizRepository;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> stats() {
        return ResponseEntity.ok(ApiResponse.ok("System analytics loaded", Map.of(
                "users", userRepository.count(),
                "documents", documentRepository.count(),
                "quizzes", quizRepository.count()
        )));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<?>> users(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok("Users loaded", userRepository.findAll(pageable)
                .map(user -> Map.of("id", user.getId(), "name", user.getFullName(), "email", user.getEmail()))));
    }
}
