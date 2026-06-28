import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { VerificationService } from '../../services/verification.service';

@Component({ selector: 'app-verification-wizard', templateUrl: './verification-wizard.component.html' })
export class VerificationWizardComponent {
  step = 1;
  session: any = null;
  documentType = '';
  frontFile: File | null = null;
  selfieFile: File | null = null;
  error = ''; loading = false;

  docTypes = [
    { value: 'PASSPORT', label: 'Passport', icon: 'fas fa-passport' },
    { value: 'DRIVERS_LICENSE', label: "Driver's License", icon: 'fas fa-id-card' },
    { value: 'NATIONAL_ID', label: 'National ID', icon: 'fas fa-id-badge' },
    { value: 'RESIDENCE_PERMIT', label: 'Residence Permit', icon: 'fas fa-home' }
  ];

  constructor(private verService: VerificationService, private router: Router) {}

  startSession(): void {
    this.loading = true; this.error = '';
    this.verService.startSession(this.documentType).subscribe({
      next: res => { this.session = res.data; this.step = 2; this.loading = false; },
      error: err => { this.error = err.error?.message || 'Failed to start session'; this.loading = false; }
    });
  }

  onFrontFile(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files?.length) this.frontFile = input.files[0];
  }

  onSelfieFile(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files?.length) this.selfieFile = input.files[0];
  }

  uploadFront(): void {
    if (!this.frontFile || !this.session) return;
    this.loading = true; this.error = '';
    this.verService.uploadDocument(this.session.id, this.frontFile, 'FRONT').subscribe({
      next: () => { this.step = 3; this.loading = false; },
      error: err => { this.error = err.error?.message || 'Upload failed'; this.loading = false; }
    });
  }

  uploadSelfieAndSubmit(): void {
    if (!this.selfieFile || !this.session) return;
    this.loading = true; this.error = '';
    this.verService.uploadDocument(this.session.id, this.selfieFile, 'SELFIE').subscribe({
      next: () => { this.step = 4; this.loading = false; },
      error: err => { this.error = err.error?.message || 'Upload failed'; this.loading = false; }
    });
  }

  goToDetail(): void {
    this.router.navigate(['/verify', this.session.id]);
  }
}
