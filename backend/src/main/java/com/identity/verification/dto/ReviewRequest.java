package com.identity.verification.dto;

import javax.validation.constraints.NotBlank;

public class ReviewRequest {
    @NotBlank private String decision;
    private String notes;

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
