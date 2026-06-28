import { Injectable } from '@angular/core';
import { HttpInterceptor, HttpRequest, HttpHandler, HttpEvent } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  constructor(private authService: AuthService, private router: Router) {}

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const user = this.authService.currentUser;
    if (user?.token) {
      req = req.clone({ setHeaders: { Authorization: `Bearer ${user.token}` } });
    }
    return next.handle(req).pipe(
      catchError(err => {
        if (err.status === 401) { this.authService.logout(); this.router.navigate(['/login']); }
        return throwError(err);
      })
    );
  }
}
