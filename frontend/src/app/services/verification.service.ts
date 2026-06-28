import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class VerificationService {
  constructor(private http: HttpClient) {}

  startSession(documentType: string): Observable<any> {
    return this.http.post<any>('/api/verify/start', { documentType });
  }

  getMySessions(): Observable<any> {
    return this.http.get<any>('/api/verify/my');
  }

  getSessionById(id: number): Observable<any> {
    return this.http.get<any>(`/api/verify/${id}`);
  }

  trackByReference(ref: string): Observable<any> {
    return this.http.get<any>(`/api/verify/track/${ref}`);
  }

  getResult(sessionId: number): Observable<any> {
    return this.http.get<any>(`/api/verify/${sessionId}/result`);
  }

  getAuditLog(sessionId: number): Observable<any> {
    return this.http.get<any>(`/api/verify/${sessionId}/audit`);
  }

  getManualReviewQueue(): Observable<any> {
    return this.http.get<any>('/api/verify/manual-review');
  }

  reviewSession(id: number, decision: string, notes: string): Observable<any> {
    return this.http.post<any>(`/api/verify/${id}/review`, { decision, notes });
  }

  uploadDocument(sessionId: number, file: File, side: string): Observable<any> {
    const fd = new FormData();
    fd.append('file', file);
    fd.append('side', side);
    return this.http.post<any>(`/api/documents/upload/${sessionId}`, fd);
  }

  getDocuments(sessionId: number): Observable<any> {
    return this.http.get<any>(`/api/documents/session/${sessionId}`);
  }

  getAdminDashboard(): Observable<any> {
    return this.http.get<any>('/api/admin/dashboard');
  }

  getAllSessions(status?: string): Observable<any> {
    const url = status ? `/api/admin/sessions?status=${status}` : '/api/admin/sessions';
    return this.http.get<any>(url);
  }

  getAllUsers(): Observable<any> {
    return this.http.get<any>('/api/admin/users');
  }

  toggleUser(id: number): Observable<any> {
    return this.http.put<any>(`/api/admin/users/${id}/toggle`, {});
  }

  getAuditAll(): Observable<any> {
    return this.http.get<any>('/api/admin/audit');
  }
}
