import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({ selector: 'app-register', templateUrl: './register.component.html' })
export class RegisterComponent {
  form = { firstName: '', lastName: '', email: '', password: '', phone: '' };
  error = ''; loading = false; success = false;

  constructor(private authService: AuthService, private router: Router) {}

  onSubmit(): void {
    this.loading = true; this.error = '';
    this.authService.register(this.form).subscribe({
      next: res => {
        if (res.success) { this.success = true; setTimeout(() => this.router.navigate(['/login']), 1500); }
        else this.error = res.message;
        this.loading = false;
      },
      error: err => { this.error = err.error?.message || 'Registration failed'; this.loading = false; }
    });
  }
}
