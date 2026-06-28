package com.identity.verification.service;

import com.identity.verification.model.VerificationResult;
import com.identity.verification.model.VerificationSession;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class ThirdPartyVerificationService {

    private static final String PROVIDER_NAME = "IDVeri-Pro";

    public VerificationResult verify(VerificationSession session) {
        VerificationResult result = new VerificationResult();
        result.setSessionId(session.getId());
        result.setSessionReference(session.getSessionReference());
        result.setProviderName(PROVIDER_NAME);
        result.setProviderReferenceId("IDVP-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());

        double docScore = simulateScore(0.75, 0.99);
        double faceScore = simulateScore(0.70, 0.99);
        double livenessScore = simulateScore(0.80, 0.99);
        double overall = (docScore * 0.4) + (faceScore * 0.4) + (livenessScore * 0.2);

        result.setDocumentAuthenticityScore(round(docScore));
        result.setFaceMatchScore(round(faceScore));
        result.setLivenessScore(round(livenessScore));
        result.setOverallScore(round(overall));

        result.setExtractedFirstName(session.getUserName().split(" ")[0]);
        result.setExtractedLastName(session.getUserName().contains(" ")
            ? session.getUserName().split(" ")[1] : "");
        result.setExtractedDateOfBirth("1985-06-15");
        result.setExtractedDocumentNumber(generateDocNumber(session.getDocumentType()));
        result.setExtractedNationality("US");
        result.setExtractedExpiryDate("2028-12-31");

        result.setDocumentExpired(false);
        result.setFaceMismatch(faceScore < 0.75);
        result.setDocumentTampered(docScore < 0.75);

        if (overall >= 0.85) {
            result.setOutcome(VerificationResult.ResultOutcome.APPROVED);
        } else if (overall >= 0.65) {
            result.setOutcome(VerificationResult.ResultOutcome.MANUAL_REVIEW);
            result.setFailureReasons("Confidence below auto-approval threshold");
        } else {
            result.setOutcome(VerificationResult.ResultOutcome.REJECTED);
            result.setFailureReasons(buildFailureReasons(result));
        }

        result.setRawProviderResponse(buildRawResponse(result));
        return result;
    }

    private double simulateScore(double min, double max) {
        return min + Math.random() * (max - min);
    }

    private double round(double val) {
        return Math.round(val * 100.0) / 100.0;
    }

    private String generateDocNumber(VerificationSession.DocumentType type) {
        if (type == null) return "DOC" + (int)(Math.random() * 1000000);
        switch (type) {
            case PASSPORT: return "P" + (int)(Math.random() * 100000000);
            case DRIVERS_LICENSE: return "DL" + (int)(Math.random() * 10000000);
            case NATIONAL_ID: return "NID" + (int)(Math.random() * 10000000);
            default: return "RP" + (int)(Math.random() * 10000000);
        }
    }

    private String buildFailureReasons(VerificationResult r) {
        StringBuilder sb = new StringBuilder();
        if (r.isDocumentTampered()) sb.append("Document may be tampered; ");
        if (r.isFaceMismatch()) sb.append("Face does not match document; ");
        if (r.isDocumentExpired()) sb.append("Document has expired; ");
        return sb.toString().trim();
    }

    private String buildRawResponse(VerificationResult r) {
        return "{\"provider\":\"" + r.getProviderName() + "\",\"ref\":\"" + r.getProviderReferenceId()
            + "\",\"outcome\":\"" + r.getOutcome() + "\",\"overall_score\":" + r.getOverallScore() + "}";
    }
}
