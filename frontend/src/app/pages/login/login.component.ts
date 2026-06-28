import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({ selector: 'app-login', templateUrl: './login.component.html' })
export class LoginComponent {
  form = { email: '', password: '' };
  error = ''; loading = false;

  constructor(private authService: AuthService, private router: Router) {}

  onSubmit(): void {
    this.loading = true; this.error = '';
    this.authService.login(this.form).subscribe({
      next: res => {
        if (res.success) this.router.navigate(['/dashboard']);
        else this.error = res.message;
        this.loading = false;
      },
      error: err => { this.error = err.error?.message || 'Login failed'; this.loading = false; }
    });
  }
}
