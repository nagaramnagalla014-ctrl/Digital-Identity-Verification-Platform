package com.identity.verification.repository;

import com.identity.verification.model.VerificationSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VerificationSessionRepository extends JpaRepository<VerificationSession, Long> {
    Optional<VerificationSession> findBySessionReference(String sessionReference);
    List<VerificationSession> findByUserId(Long userId);
    List<VerificationSession> findByStatus(VerificationSession.SessionStatus status);
    List<VerificationSession> findByUserIdOrderByCreatedAtDesc(Long userId);
    long countByStatus(VerificationSession.SessionStatus status);
}
