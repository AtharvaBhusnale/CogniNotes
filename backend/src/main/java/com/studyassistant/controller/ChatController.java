package com.studyassistant.controller;

import com.studyassistant.dto.ApiResponse;
import com.studyassistant.dto.StudyDtos.ChatRequest;
import com.studyassistant.dto.StudyDtos.ChatResponse;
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
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {
    private final StudyService studyService;

    @PostMapping
    public ResponseEntity<ApiResponse<ChatResponse>> chat(@Valid @RequestBody ChatRequest request,
                                                          @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Answer generated", studyService.chat(request, principal.user())));
    }
}
