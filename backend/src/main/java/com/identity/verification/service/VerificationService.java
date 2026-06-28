package com.identity.verification.service;

import com.identity.verification.exception.IdentityVerificationException;
import com.identity.verification.model.*;
import com.identity.verification.repository.IdentityDocumentRepository;
import com.identity.verification.repository.VerificationResultRepository;
import com.identity.verification.repository.VerificationSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class VerificationService {

    @Autowired private VerificationSessionRepository sessionRepository;
    @Autowired private VerificationResultRepository resultRepository;
    @Autowired private IdentityDocumentRepository documentRepository;
    @Autowired private ThirdPartyVerificationService providerService;
    @Autowired private RedisService redisService;

    public VerificationSession start(String documentType, User user) {
        VerificationSession session = new VerificationSession();
        session.setSessionReference("VER-" + UUID.randomUUID().toString().substring(0, 16).toUpperCase());
        session.setUserId(user.getId());
        session.setUserEmail(user.getEmail());
        session.setUserName(user.getFullName());
        session.setDocumentType(VerificationSession.DocumentType.valueOf(documentType));
        session.setStatus(VerificationSession.SessionStatus.INITIATED);
        VerificationSession saved = sessionRepository.save(session);
        redisService.cacheSessionStatus(saved.getSessionReference(), "INITIATED");
        return saved;
    }

    public VerificationSession getById(Long id) {
        return sessionRepository.findById(id)
            .orElseThrow(() -> new IdentityVerificationException("Session not found: " + id));
    }

    public VerificationSession getByReference(String ref) {
        return sessionRepository.findBySessionReference(ref)
            .orElseThrow(() -> new IdentityVerificationException("Session not found: " + ref));
    }

    public List<VerificationSession> getMySessions(Long userId) {
        return sessionRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<VerificationSession> getAll() {
        return sessionRepository.findAll();
    }

    public List<VerificationSession> getByStatus(VerificationSession.SessionStatus status) {
        return sessionRepository.findByStatus(status);
    }

    public void advanceAfterUpload(VerificationSession session, IdentityDocument.DocumentSide side,
                                   User uploader, AuditService auditService) {
        List<IdentityDocument> docs = documentRepository.findBySessionId(session.getId());
        boolean hasFront = docs.stream().anyMatch(d -> d.getSide() == IdentityDocument.DocumentSide.FRONT);
        boolean hasSelfie = docs.stream().anyMatch(d -> d.getSide() == IdentityDocument.DocumentSide.SELFIE);

        String prevStatus = session.getStatus().name();
        if (hasFront && !hasSelfie) {
            session.setStatus(VerificationSession.SessionStatus.DOCUMENTS_UPLOADED);
            sessionRepository.save(session);
            redisService.cacheSessionStatus(session.getSessionReference(), "DOCUMENTS_UPLOADED");
            auditService.log(session, uploader, "DOCUMENT_UPLOADED", prevStatus, "DOCUMENTS_UPLOADED",
                "Front document uploaded");
        } else if (hasFront && hasSelfie) {
            session.setStatus(VerificationSession.SessionStatus.PROVIDER_PENDING);
            sessionRepository.save(session);
            redisService.cacheSessionStatus(session.getSessionReference(), "PROVIDER_PENDING");
            auditService.log(session, uploader, "SELFIE_UPLOADED", prevStatus, "PROVIDER_PENDING",
                "All documents collected — submitted to provider");
            runProviderVerification(session.getId(), auditService);
        }
    }

    @Async
    public void runProviderVerification(Long sessionId, AuditService auditService) {
        VerificationSession session = getById(sessionId);
        try {
            Thread.sleep(2000);
        } catch (InterruptedException ignored) {}
        VerificationResult result = providerService.verify(session);
        resultRepository.save(result);

        session.setProviderReferenceId(result.getProviderReferenceId());
        session.setProviderName(result.getProviderName());
        session.setOverallConfidenceScore(result.getOverallScore());
        session.setExtractedFirstName(result.getExtractedFirstName());
        session.setExtractedLastName(result.getExtractedLastName());
        session.setExtractedDateOfBirth(result.getExtractedDateOfBirth());
        session.setExtractedDocumentNumber(result.getExtractedDocumentNumber());
        session.setExtractedNationality(result.getExtractedNationality());

        String prevStatus = session.getStatus().name();
        VerificationSession.SessionStatus newStatus;
        switch (result.getOutcome()) {
            case APPROVED: newStatus = VerificationSession.SessionStatus.APPROVED; break;
            case REJECTED:
                newStatus = VerificationSession.SessionStatus.REJECTED;
                session.setRejectionReason(result.getFailureReasons());
                break;
            default: newStatus = VerificationSession.SessionStatus.MANUAL_REVIEW;
        }
        session.setStatus(newStatus);
        if (newStatus == VerificationSession.SessionStatus.APPROVED || newStatus == VerificationSession.SessionStatus.REJECTED) {
            session.setCompletedAt(LocalDateTime.now());
        }
        sessionRepository.save(session);
        redisService.cacheSessionStatus(session.getSessionReference(), newStatus.name());

        User systemUser = new User();
        systemUser.setId(0L);
        systemUser.setFirstName("System");
        systemUser.setLastName("Verification");
        systemUser.setRole(User.Role.ADMIN);
        auditService.log(session, systemUser, "PROVIDER_RESULT", prevStatus, newStatus.name(),
            "Provider: " + result.getProviderName() + " | Score: " + result.getOverallScore());
    }

    public VerificationSession reviewSession(Long sessionId, String decision, String notes, User reviewer) {
        VerificationSession session = getById(sessionId);
        if (session.getStatus() != VerificationSession.SessionStatus.MANUAL_REVIEW)
            throw new IdentityVerificationException("Session is not pending manual review");

        String prevStatus = session.getStatus().name();
        VerificationSession.SessionStatus newStatus = "APPROVE".equalsIgnoreCase(decision)
            ? VerificationSession.SessionStatus.APPROVED
            : VerificationSession.SessionStatus.REJECTED;

        session.setStatus(newStatus);
        session.setReviewedById(reviewer.getId());
        session.setReviewedByName(reviewer.getFullName());
        session.setReviewNotes(notes);
        session.setCompletedAt(LocalDateTime.now());
        if (newStatus == VerificationSession.SessionStatus.REJECTED)
            session.setRejectionReason(notes);

        sessionRepository.save(session);
        redisService.cacheSessionStatus(session.getSessionReference(), newStatus.name());
        return session;
    }

    public VerificationResult getResult(Long sessionId) {
        return resultRepository.findBySessionId(sessionId).orElse(null);
    }
}
