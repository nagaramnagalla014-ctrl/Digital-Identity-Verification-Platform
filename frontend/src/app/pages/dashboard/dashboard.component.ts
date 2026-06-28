import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { VerificationService } from '../../services/verification.service';
import { VerificationSession } from '../../models/verification.model';

@Component({ selector: 'app-dashboard', templateUrl: './dashboard.component.html' })
export class DashboardComponent implements OnInit {
  sessions: VerificationSession[] = [];
  loading = true;

  statusColor: Record<string, string> = {
    INITIATED: 'primary', DOCUMENTS_UPLOADED: 'info', PROVIDER_PENDING: 'warning',
    APPROVED: 'success', REJECTED: 'danger', MANUAL_REVIEW: 'warning', EXPIRED: 'secondary'
  };

  constructor(public authService: AuthService, private verService: VerificationService) {}

  ngOnInit(): void {
    const obs = this.authService.isStaff
      ? this.verService.getAllSessions()
      : this.verService.getMySessions();
    obs.subscribe({
      next: res => { this.sessions = res.data || []; this.loading = false; },
      error: () => this.loading = false
    });
  }

  get approved(): number { return this.sessions.filter(s => s.status === 'APPROVED').length; }
  get rejected(): number { return this.sessions.filter(s => s.status === 'REJECTED').length; }
  get inProgress(): number { return this.sessions.filter(s => !['APPROVED','REJECTED','EXPIRED'].includes(s.status)).length; }
  get manualReview(): number { return this.sessions.filter(s => s.status === 'MANUAL_REVIEW').length; }
}
