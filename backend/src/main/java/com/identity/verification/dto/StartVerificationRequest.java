package com.identity.verification.dto;

import javax.validation.constraints.NotBlank;

public class StartVerificationRequest {
    @NotBlank private String documentType;

    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }
}
