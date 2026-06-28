package com.identity.verification.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "verification_results")
public class VerificationResult {

    public enum ResultOutcome { APPROVED, REJECTED, MANUAL_REVIEW }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long sessionId;
    private String sessionReference;
    private String providerName;
    private String providerReferenceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResultOutcome outcome;

    private Double overallScore;
    private Double documentAuthenticityScore;
    private Double faceMatchScore;
    private Double livenessScore;

    private String extractedFirstName;
    private String extractedLastName;
    private String extractedDateOfBirth;
    private String extractedDocumentNumber;
    private String extractedNationality;
    private String extractedExpiryDate;

    private boolean documentExpired;
    private boolean faceMismatch;
    private boolean documentTampered;

    @Column(length = 2000)
    private String failureReasons;

    @Column(length = 4000)
    private String rawProviderResponse;

    private LocalDateTime processedAt;
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        processedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    public String getSessionReference() { return sessionReference; }
    public void setSessionReference(String sessionReference) { this.sessionReference = sessionReference; }
    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
    public String getProviderReferenceId() { return providerReferenceId; }
    public void setProviderReferenceId(String providerReferenceId) { this.providerReferenceId = providerReferenceId; }
    public ResultOutcome getOutcome() { return outcome; }
    public void setOutcome(ResultOutcome outcome) { this.outcome = outcome; }
    public Double getOverallScore() { return overallScore; }
    public void setOverallScore(Double overallScore) { this.overallScore = overallScore; }
    public Double getDocumentAuthenticityScore() { return documentAuthenticityScore; }
    public void setDocumentAuthenticityScore(Double documentAuthenticityScore) { this.documentAuthenticityScore = documentAuthenticityScore; }
    public Double getFaceMatchScore() { return faceMatchScore; }
    public void setFaceMatchScore(Double faceMatchScore) { this.faceMatchScore = faceMatchScore; }
    public Double getLivenessScore() { return livenessScore; }
    public void setLivenessScore(Double livenessScore) { this.livenessScore = livenessScore; }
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
    public String getExtractedExpiryDate() { return extractedExpiryDate; }
    public void setExtractedExpiryDate(String extractedExpiryDate) { this.extractedExpiryDate = extractedExpiryDate; }
    public boolean isDocumentExpired() { return documentExpired; }
    public void setDocumentExpired(boolean documentExpired) { this.documentExpired = documentExpired; }
    public boolean isFaceMismatch() { return faceMismatch; }
    public void setFaceMismatch(boolean faceMismatch) { this.faceMismatch = faceMismatch; }
    public boolean isDocumentTampered() { return documentTampered; }
    public void setDocumentTampered(boolean documentTampered) { this.documentTampered = documentTampered; }
    public String getFailureReasons() { return failureReasons; }
    public void setFailureReasons(String failureReasons) { this.failureReasons = failureReasons; }
    public String getRawProviderResponse() { return rawProviderResponse; }
    public void setRawProviderResponse(String rawProviderResponse) { this.rawProviderResponse = rawProviderResponse; }
    public LocalDateTime getProcessedAt() { return processedAt; }
    public void setProcessedAt(LocalDateTime processedAt) { this.processedAt = processedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
