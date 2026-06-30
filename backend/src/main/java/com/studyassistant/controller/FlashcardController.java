package com.studyassistant.controller;

import com.studyassistant.dto.ApiResponse;
import com.studyassistant.dto.StudyDtos.GenerateFlashcardsRequest;
import com.studyassistant.dto.StudyDtos.FlashcardResponse;
import com.studyassistant.security.UserPrincipal;
import com.studyassistant.service.StudyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/flashcards")
@RequiredArgsConstructor
public class FlashcardController {
    private final StudyService studyService;

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<List<FlashcardResponse>>> generate(@Valid @RequestBody GenerateFlashcardsRequest request,
                                                                         @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Flashcards generated", studyService.generateFlashcards(request.documentId(), request.mode(), principal.user())));
    }

    @PostMapping("/generate/{documentId}")
    public ResponseEntity<ApiResponse<List<FlashcardResponse>>> generate(@PathVariable Long documentId,
                                                                         @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Flashcards generated", studyService.generateFlashcards(documentId, "BRIEF", principal.user())));
    }
}
