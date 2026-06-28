package com.identity.verification.service;

import com.identity.verification.exception.IdentityVerificationException;
import com.identity.verification.model.IdentityDocument;
import com.identity.verification.model.User;
import com.identity.verification.model.VerificationSession;
import com.identity.verification.repository.IdentityDocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

@Service
public class DocumentService {

    @Autowired private IdentityDocumentRepository documentRepository;
    @Autowired private VerificationService verificationService;
    @Autowired private S3Service s3Service;
    @Autowired private AuditService auditService;

    public IdentityDocument upload(Long sessionId, MultipartFile file, String side, User uploader) {
        VerificationSession session = verificationService.getById(sessionId);
        validateUploadPermission(session, uploader);
        validateFile(file);

        IdentityDocument.DocumentSide docSide;
        try {
            docSide = IdentityDocument.DocumentSide.valueOf(side.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IdentityVerificationException("Invalid document side. Use FRONT, BACK, or SELFIE");
        }

        String s3Key;
        try {
            s3Key = s3Service.uploadDocument(sessionId, side, file);
        } catch (IOException e) {
            throw new IdentityVerificationException("File upload failed: " + e.getMessage());
        }

        documentRepository.findBySessionIdAndSide(sessionId, docSide).ifPresent(old -> {
            try { s3Service.deleteObject(old.getS3Key()); } catch (Exception ignored) {}
            documentRepository.delete(old);
        });

        IdentityDocument doc = new IdentityDocument();
        doc.setSessionId(sessionId);
        doc.setUploadedById(uploader.getId());
        doc.setUploadedByName(uploader.getFullName());
        doc.setSide(docSide);
        doc.setStatus(IdentityDocument.DocumentStatus.VALIDATED);
        doc.setS3Key(s3Key);
        doc.setS3Bucket(s3Service.getBucket());
        doc.setOriginalFileName(file.getOriginalFilename());
        doc.setMimeType(file.getContentType());
        doc.setFileSize(file.getSize());
        doc.setQualityScore(0.95);
        IdentityDocument saved = documentRepository.save(doc);

        String prevStatus = session.getStatus().name();
        verificationService.advanceAfterUpload(session, docSide, uploader, auditService);
        return saved;
    }

    public List<IdentityDocument> getForSession(Long sessionId) {
        return documentRepository.findBySessionId(sessionId);
    }

    public String getDownloadUrl(Long documentId) {
        IdentityDocument doc = documentRepository.findById(documentId)
            .orElseThrow(() -> new IdentityVerificationException("Document not found"));
        return s3Service.getPresignedUrl(doc.getS3Key());
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IdentityVerificationException("File is empty");
        long maxBytes = 10L * 1024 * 1024;
        if (file.getSize() > maxBytes) throw new IdentityVerificationException("File exceeds 10MB limit");
        String ct = file.getContentType();
        if (ct == null || (!ct.startsWith("image/") && !ct.equals("application/pdf")))
            throw new IdentityVerificationException("Only images and PDFs are accepted");
    }

    private void validateUploadPermission(VerificationSession session, User uploader) {
        if (!session.getUserId().equals(uploader.getId()) && uploader.getRole() == User.Role.CUSTOMER)
            throw new IdentityVerificationException("Cannot upload documents for another user's session");
        if (session.getStatus() == VerificationSession.SessionStatus.APPROVED
                || session.getStatus() == VerificationSession.SessionStatus.REJECTED
                || session.getStatus() == VerificationSession.SessionStatus.EXPIRED)
            throw new IdentityVerificationException("Cannot upload to a " + session.getStatus() + " session");
    }
}
