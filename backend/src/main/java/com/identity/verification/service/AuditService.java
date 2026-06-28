package com.identity.verification.service;

import com.identity.verification.model.AuditLog;
import com.identity.verification.model.User;
import com.identity.verification.model.VerificationSession;
import com.identity.verification.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AuditService {

    @Autowired private AuditLogRepository auditLogRepository;

    public void log(VerificationSession session, User actor, String action, String fromStatus, String toStatus, String details) {
        AuditLog log = new AuditLog();
        log.setSessionId(session.getId());
        log.setSessionReference(session.getSessionReference());
        log.setPerformedById(actor.getId());
        log.setPerformedByName(actor.getFullName());
        log.setPerformedByRole(actor.getRole().name());
        log.setAction(action);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setDetails(details);
        auditLogRepository.save(log);
    }

    public List<AuditLog> getForSession(Long sessionId) {
        return auditLogRepository.findBySessionIdOrderByOccurredAtDesc(sessionId);
    }

    public List<AuditLog> getAll() {
        return auditLogRepository.findAllByOrderByOccurredAtDesc();
    }
}
