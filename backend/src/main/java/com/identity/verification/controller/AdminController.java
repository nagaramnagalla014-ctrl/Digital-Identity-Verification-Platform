package com.identity.verification.controller;

import com.identity.verification.dto.ApiResponse;
import com.identity.verification.model.AuditLog;
import com.identity.verification.model.User;
import com.identity.verification.model.VerificationSession;
import com.identity.verification.repository.UserRepository;
import com.identity.verification.repository.VerificationSessionRepository;
import com.identity.verification.service.AuditService;
import com.identity.verification.service.VerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired private VerificationService verificationService;
    @Autowired private VerificationSessionRepository sessionRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private AuditService auditService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> dashboard() {
        Map<String, Object> stats = new HashMap<>();
        List<VerificationSession> all = verificationService.getAll();
        stats.put("totalSessions", all.size());
        stats.put("totalUsers", userRepository.count());
        stats.put("approved", sessionRepository.countByStatus(VerificationSession.SessionStatus.APPROVED));
        stats.put("rejected", sessionRepository.countByStatus(VerificationSession.SessionStatus.REJECTED));
        stats.put("manualReview", sessionRepository.countByStatus(VerificationSession.SessionStatus.MANUAL_REVIEW));
        stats.put("pending", sessionRepository.countByStatus(VerificationSession.SessionStatus.INITIATED)
            + sessionRepository.countByStatus(VerificationSession.SessionStatus.DOCUMENTS_UPLOADED)
            + sessionRepository.countByStatus(VerificationSession.SessionStatus.PROVIDER_PENDING));
        stats.put("recentSessions", all.stream().limit(10).toArray());
        return ResponseEntity.ok(ApiResponse.ok(stats));
    }

    @GetMapping("/sessions")
    public ResponseEntity<ApiResponse<List<VerificationSession>>> getSessions(
            @RequestParam(required = false) String status) {
        List<VerificationSession> sessions = (status != null && !status.isEmpty())
            ? verificationService.getByStatus(VerificationSession.SessionStatus.valueOf(status))
            : verificationService.getAll();
        return ResponseEntity.ok(ApiResponse.ok(sessions));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<User>>> getUsers() {
        return ResponseEntity.ok(ApiResponse.ok(userRepository.findAll()));
    }

    @PutMapping("/users/{id}/toggle")
    public ResponseEntity<ApiResponse<User>> toggleUser(@PathVariable Long id) {
        return userRepository.findById(id).map(user -> {
            user.setActive(!user.isActive());
            userRepository.save(user);
            return ResponseEntity.ok(ApiResponse.ok("User status toggled", user));
        }).orElse(ResponseEntity.notFound().<ApiResponse<User>>build());
    }

    @GetMapping("/audit")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAudit() {
        return ResponseEntity.ok(ApiResponse.ok(auditService.getAll()));
    }
}
