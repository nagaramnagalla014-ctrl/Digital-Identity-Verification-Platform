package com.identity.verification.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "verification_sessions")
public class VerificationSession {

    public enum SessionStatus {
        INITIATED, DOCUMENTS_UPLOADED, PROVIDER_PENDING,
        APPROVED, REJECTED, MANUAL_REVIEW, EXPIRED
    }

    public enum DocumentType {
        PASSPORT, DRIVERS_LICENSE, NATIONAL_ID, RESIDENCE_PERMIT
    }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String sessionReference;

    private Long userId;
    private String userEmail;
    private String userName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status = SessionStatus.INITIATED;

    @Enumerated(EnumType.STRING)
    private DocumentType documentType;

    private String providerReferenceId;
    private String providerName;

    private String extractedFirstName;
    private String extractedLastName;
    private String extractedDateOfBirth;
    private String extractedDocumentNumber;
    private String extractedNationality;

    private Double overallConfidenceScore;
    private String rejectionReason;
    private String reviewNotes;

    private Long reviewedById;
    private String reviewedByName;

    private LocalDateTime initiatedAt;
    private LocalDateTime completedAt;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        initiatedAt = LocalDateTime.now();
        expiresAt = LocalDateTime.now().plusHours(24);
    }
    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSessionReference() { return sessionReference; }
    public void setSessionReference(String sessionReference) { this.sessionReference = sessionReference; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public SessionStatus getStatus() { return status; }
    public void setStatus(SessionStatus status) { this.status = status; }
    public DocumentType getDocumentType() { return documentType; }
    public void setDocumentType(DocumentType documentType) { this.documentType = documentType; }
    public String getProviderReferenceId() { return providerReferenceId; }
    public void setProviderReferenceId(String providerReferenceId) { this.providerReferenceId = providerReferenceId; }
    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
    public String getExtractedFirstName() { return extractedFirstName; }
    public void setExtractedFirstName(String extractedFirstName) { this.extractedFirstName = extractedFirstName; }
    public String getExtractedLastName() { return extractedLastName; }
    public void setExtractedLastName(String extractedLastName) { this.extractedLastName = extractedLastName; }
    public String getExtractedDateOfBirth() { return extractedDateOfBirth; }
    public void setExtractedDateOfBirth(String extractedDateOfBirth) { this.extractedDateOfBirth = extractedDateOfBirth; }
    public String getExtractedDocumentNumber() { return extractedDocumentNumber; }
    public void setExtractedDocumentNumber(String extractedDocumentNumber) { this.extractedDocumentNumber = extractedDocumentNumber; }
    public String getExtractedNationality() { return extractedNationality; }
    public void setExtractedNationality(String extractedNationality) { this.extractedNationality = extractedNationality; }
    public Double getOverallConfidenceScore() { return overallConfidenceScore; }
    public void setOverallConfidenceScore(Double overallConfidenceScore) { this.overallConfidenceScore = overallConfidenceScore; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public String getReviewNotes() { return reviewNotes; }
    public void setReviewNotes(String reviewNotes) { this.reviewNotes = reviewNotes; }
    public Long getReviewedById() { return reviewedById; }
    public void setReviewedById(Long reviewedById) { this.reviewedById = reviewedById; }
    public String getReviewedByName() { return reviewedByName; }
    public void setReviewedByName(String reviewedByName) { this.reviewedByName = reviewedByName; }
    public LocalDateTime getInitiatedAt() { return initiatedAt; }
    public void setInitiatedAt(LocalDateTime initiatedAt) { this.initiatedAt = initiatedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
