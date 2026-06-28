package com.identity.verification.repository;

import com.identity.verification.model.IdentityDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface IdentityDocumentRepository extends JpaRepository<IdentityDocument, Long> {
    List<IdentityDocument> findBySessionId(Long sessionId);
    Optional<IdentityDocument> findBySessionIdAndSide(Long sessionId, IdentityDocument.DocumentSide side);
    List<IdentityDocument> findBySessionIdAndStatus(Long sessionId, IdentityDocument.DocumentStatus status);
}
