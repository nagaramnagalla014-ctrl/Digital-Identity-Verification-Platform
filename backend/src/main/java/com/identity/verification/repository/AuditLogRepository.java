package com.identity.verification.repository;

import com.identity.verification.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findBySessionIdOrderByOccurredAtDesc(Long sessionId);
    List<AuditLog> findAllByOrderByOccurredAtDesc();
    List<AuditLog> findByPerformedById(Long userId);
}
