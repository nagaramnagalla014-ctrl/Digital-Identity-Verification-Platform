package com.identity.verification.controller;

import com.identity.verification.dto.ApiResponse;
import com.identity.verification.model.IdentityDocument;
import com.identity.verification.model.User;
import com.identity.verification.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    @Autowired private DocumentService documentService;

    @PostMapping("/upload/{sessionId}")
    public ResponseEntity<ApiResponse<IdentityDocument>> upload(
            @PathVariable Long sessionId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("side") String side,
            @AuthenticationPrincipal User user) {
        try {
            return ResponseEntity.ok(ApiResponse.ok("Document uploaded successfully",
                documentService.upload(sessionId, file, side, user)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<ApiResponse<List<IdentityDocument>>> getForSession(
            @PathVariable Long sessionId) {
        return ResponseEntity.ok(ApiResponse.ok(documentService.getForSession(sessionId)));
    }

    @GetMapping("/{documentId}/download-url")
    public ResponseEntity<ApiResponse<String>> getDownloadUrl(@PathVariable Long documentId) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(documentService.getDownloadUrl(documentId)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
