import { Component, OnInit, OnDestroy } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { VerificationService } from '../../services/verification.service';
import { AuthService } from '../../services/auth.service';
import { VerificationSession, VerificationResult, IdentityDocument, AuditLog } from '../../models/verification.model';

@Component({ selector: 'app-verification-detail', templateUrl: './verification-detail.component.html' })
export class VerificationDetailComponent implements OnInit, OnDestroy {
  session: VerificationSession | null = null;
  result: VerificationResult | null = null;
  documents: IdentityDocument[] = [];
  auditLogs: AuditLog[] = [];
  loading = true; activeTab = 'overview';
  private pollInterval: any;

  statusColor: Record<string, string> = {
    INITIATED: 'primary', DOCUMENTS_UPLOADED: 'info', PROVIDER_PENDING: 'warning',
    APPROVED: 'success', REJECTED: 'danger', MANUAL_REVIEW: 'warning', EXPIRED: 'secondary'
  };

  constructor(
    private route: ActivatedRoute,
    private verService: VerificationService,
    public authService: AuthService
  ) {}

  ngOnInit(): void {
    const id = +this.route.snapshot.params['id'];
    this.loadAll(id);
    this.pollInterval = setInterval(() => {
      if (this.session && ['INITIATED','DOCUMENTS_UPLOADED','PROVIDER_PENDING'].includes(this.session.status)) {
        this.loadAll(id);
      }
    }, 5000);
  }

  ngOnDestroy(): void { clearInterval(this.pollInterval); }

  loadAll(id: number): void {
    this.verService.getSessionById(id).subscribe(res => {
      this.session = res.data;
      this.loading = false;
      if (['APPROVED','REJECTED','MANUAL_REVIEW'].includes(this.session?.status || '')) {
        clearInterval(this.pollInterval);
      }
    });
    this.verService.getDocuments(id).subscribe(res => this.documents = res.data || []);
    this.verService.getResult(id).subscribe(res => this.result = res.data);
    this.verService.getAuditLog(id).subscribe(res => this.auditLogs = res.data || []);
  }

  scorePercent(val?: number): number { return Math.round((val || 0) * 100); }
  scoreClass(val?: number): string {
    const pct = this.scorePercent(val);
    return pct >= 85 ? 'bg-success' : pct >= 65 ? 'bg-warning' : 'bg-danger';
  }
}
