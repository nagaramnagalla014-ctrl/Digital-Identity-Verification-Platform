package com.identity.verification.controller;

import com.identity.verification.dto.*;
import com.identity.verification.model.*;
import com.identity.verification.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/verify")
public class VerificationController {

    @Autowired private VerificationService verificationService;
    @Autowired private AuditService auditService;

    @PostMapping("/start")
    public ResponseEntity<ApiResponse<VerificationSession>> start(
            @Valid @RequestBody StartVerificationRequest req,
            @AuthenticationPrincipal User user) {
        try {
            return ResponseEntity.ok(ApiResponse.ok("Verification session started",
                verificationService.start(req.getDocumentType(), user)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<VerificationSession>>> mySessions(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.ok(verificationService.getMySessions(user.getId())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VerificationSession>> getById(@PathVariable Long id,
            @AuthenticationPrincipal User user) {
        VerificationSession session = verificationService.getById(id);
        if (user.getRole() == User.Role.CUSTOMER && !session.getUserId().equals(user.getId()))
            return ResponseEntity.status(403).body(ApiResponse.error("Access denied"));
        return ResponseEntity.ok(ApiResponse.ok(session));
    }

    @GetMapping("/track/{reference}")
    public ResponseEntity<ApiResponse<VerificationSession>> track(@PathVariable String reference) {
        return ResponseEntity.ok(ApiResponse.ok(verificationService.getByReference(reference)));
    }

    @GetMapping("/{id}/result")
    public ResponseEntity<ApiResponse<VerificationResult>> getResult(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(verificationService.getResult(id)));
    }

    @GetMapping("/{id}/audit")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAudit(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(auditService.getForSession(id)));
    }

    @GetMapping("/manual-review")
    public ResponseEntity<ApiResponse<List<VerificationSession>>> getManualReview() {
        return ResponseEntity.ok(ApiResponse.ok(
            verificationService.getByStatus(VerificationSession.SessionStatus.MANUAL_REVIEW)));
    }

    @PostMapping("/{id}/review")
    public ResponseEntity<ApiResponse<VerificationSession>> review(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest req,
            @AuthenticationPrincipal User reviewer) {
        try {
            return ResponseEntity.ok(ApiResponse.ok("Review decision recorded",
                verificationService.reviewSession(id, req.getDecision(), req.getNotes(), reviewer)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
