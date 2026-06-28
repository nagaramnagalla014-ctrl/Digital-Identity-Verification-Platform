package com.identity.verification.repository;

import com.identity.verification.model.VerificationResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface VerificationResultRepository extends JpaRepository<VerificationResult, Long> {
    Optional<VerificationResult> findBySessionId(Long sessionId);
    Optional<VerificationResult> findBySessionReference(String sessionReference);
}
