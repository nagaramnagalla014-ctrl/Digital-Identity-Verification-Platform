import { Component, OnInit } from '@angular/core';
import { VerificationService } from '../../services/verification.service';

@Component({ selector: 'app-admin-dashboard', templateUrl: './admin-dashboard.component.html' })
export class AdminDashboardComponent implements OnInit {
  stats: any = null; users: any[] = []; auditLogs: any[] = [];
  sessions: any[] = []; activeTab = 'overview'; loading = true;
  statusFilter = '';

  statusColor: Record<string, string> = {
    INITIATED: 'primary', DOCUMENTS_UPLOADED: 'info', PROVIDER_PENDING: 'warning',
    APPROVED: 'success', REJECTED: 'danger', MANUAL_REVIEW: 'warning', EXPIRED: 'secondary'
  };

  constructor(private verService: VerificationService) {}

  ngOnInit(): void {
    this.verService.getAdminDashboard().subscribe(res => { this.stats = res.data; this.loading = false; });
    this.verService.getAllUsers().subscribe(res => this.users = res.data || []);
    this.verService.getAuditAll().subscribe(res => this.auditLogs = (res.data || []).slice(0, 100));
    this.loadSessions();
  }

  loadSessions(): void {
    this.verService.getAllSessions(this.statusFilter || undefined).subscribe(res => this.sessions = res.data || []);
  }

  toggleUser(id: number): void {
    this.verService.toggleUser(id).subscribe(() =>
      this.verService.getAllUsers().subscribe(res => this.users = res.data || []));
  }
}
