export type SessionStatus = 'INITIATED' | 'DOCUMENTS_UPLOADED' | 'PROVIDER_PENDING' | 'APPROVED' | 'REJECTED' | 'MANUAL_REVIEW' | 'EXPIRED';
export type DocumentType = 'PASSPORT' | 'DRIVERS_LICENSE' | 'NATIONAL_ID' | 'RESIDENCE_PERMIT';
export type DocumentSide = 'FRONT' | 'BACK' | 'SELFIE';

export interface VerificationSession {
  id: number;
  sessionReference: string;
  userId: number;
  userEmail: string;
  userName: string;
  status: SessionStatus;
  documentType: DocumentType;
  providerReferenceId?: string;
  providerName?: string;
  extractedFirstName?: string;
  extractedLastName?: string;
  extractedDateOfBirth?: string;
  extractedDocumentNumber?: string;
  extractedNationality?: string;
  overallConfidenceScore?: number;
  rejectionReason?: string;
  reviewNotes?: string;
  reviewedByName?: string;
  initiatedAt: string;
  completedAt?: string;
  expiresAt: string;
  createdAt: string;
}

export interface IdentityDocument {
  id: number;
  sessionId: number;
  uploadedByName: string;
  side: DocumentSide;
  status: 'PENDING' | 'VALIDATED' | 'REJECTED';
  originalFileName: string;
  mimeType: string;
  fileSize: number;
  qualityScore?: number;
  uploadedAt: string;
}

export interface VerificationResult {
  id: number;
  sessionId: number;
  providerName: string;
  providerReferenceId: string;
  outcome: 'APPROVED' | 'REJECTED' | 'MANUAL_REVIEW';
  overallScore: number;
  documentAuthenticityScore: number;
  faceMatchScore: number;
  livenessScore: number;
  extractedFirstName?: string;
  extractedLastName?: string;
  extractedDateOfBirth?: string;
  extractedDocumentNumber?: string;
  extractedNationality?: string;
  documentExpired: boolean;
  faceMismatch: boolean;
  documentTampered: boolean;
  failureReasons?: string;
  processedAt: string;
}

export interface AuditLog {
  id: number;
  sessionReference: string;
  performedByName: string;
  performedByRole: string;
  action: string;
  fromStatus?: string;
  toStatus?: string;
  details?: string;
  occurredAt: string;
}
