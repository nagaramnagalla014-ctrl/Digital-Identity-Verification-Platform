import { Component, OnInit } from '@angular/core';
import { VerificationService } from '../../services/verification.service';
import { VerificationSession } from '../../models/verification.model';

@Component({ selector: 'app-operator-dashboard', templateUrl: './operator-dashboard.component.html' })
export class OperatorDashboardComponent implements OnInit {
  queue: VerificationSession[] = [];
  loading = true; reviewingId: number | null = null;
  reviewDecision = ''; reviewNotes = '';
  success = ''; error = '';

  constructor(private verService: VerificationService) {}

  ngOnInit(): void { this.loadQueue(); }

  loadQueue(): void {
    this.verService.getManualReviewQueue().subscribe({
      next: res => { this.queue = res.data || []; this.loading = false; },
      error: () => this.loading = false
    });
  }

  openReview(id: number): void {
    this.reviewingId = id; this.reviewDecision = ''; this.reviewNotes = ''; this.error = '';
  }

  submitReview(): void {
    if (!this.reviewingId || !this.reviewDecision) return;
    this.verService.reviewSession(this.reviewingId, this.reviewDecision, this.reviewNotes).subscribe({
      next: res => {
        this.success = `Session ${this.reviewDecision}D successfully`;
        this.reviewingId = null;
        this.loadQueue();
      },
      error: err => this.error = err.error?.message || 'Review failed'
    });
  }
}
