package com.studyassistant.controller;

import com.studyassistant.dto.ApiResponse;
import com.studyassistant.dto.StudyDtos.AnalyticsResponse;
import com.studyassistant.security.UserPrincipal;
import com.studyassistant.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
public class AnalyticsController {
    private final StudyService studyService;

    @GetMapping
    public ResponseEntity<ApiResponse<AnalyticsResponse>> analytics(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Analytics loaded", studyService.analytics(principal.user())));
    }
}
