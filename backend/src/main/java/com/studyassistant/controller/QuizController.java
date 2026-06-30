package com.studyassistant.controller;

import com.studyassistant.dto.ApiResponse;
import com.studyassistant.dto.StudyDtos.GenerateQuizRequest;
import com.studyassistant.dto.StudyDtos.QuizResponse;
import com.studyassistant.security.UserPrincipal;
import com.studyassistant.service.StudyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/quizzes")
@RequiredArgsConstructor
public class QuizController {
    private final StudyService studyService;

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<QuizResponse>> generate(@Valid @RequestBody GenerateQuizRequest request,
                                                              @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Quiz generated", studyService.generateQuiz(request, principal.user())));
    }
}
