package com.studyassistant.controller;

import com.studyassistant.dto.ApiResponse;
import com.studyassistant.dto.StudyDtos.DocumentResponse;
import com.studyassistant.dto.StudyDtos.NotesResponse;
import com.studyassistant.security.UserPrincipal;
import com.studyassistant.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/documents")
@RequiredArgsConstructor
public class DocumentController {
    private final StudyService studyService;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> upload(@RequestParam("files") MultipartFile[] files,
                                                                      @RequestParam(value = "category", required = false) String category,
                                                                      @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Documents uploaded and processed", studyService.upload(files, category, principal.user())));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<DocumentResponse>>> documents(@PageableDefault(size = 12, sort = "createdAt") Pageable pageable,
                                                                         @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Documents loaded", studyService.documents(principal.user(), pageable)));
    }

    @DeleteMapping("/{documentId}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long documentId,
                                                    @AuthenticationPrincipal UserPrincipal principal) {
        studyService.deleteDocument(documentId, principal.user());
        return ResponseEntity.ok(ApiResponse.ok("Document deleted", null));
    }

    @PostMapping("/{documentId}/notes")
    public ResponseEntity<ApiResponse<NotesResponse>> notes(@PathVariable Long documentId,
                                                            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Notes generated", studyService.generateNotes(documentId, principal.user())));
    }
}
