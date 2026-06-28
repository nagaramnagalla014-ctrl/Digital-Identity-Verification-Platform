import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard } from './guards/auth.guard';
import { RoleGuard } from './guards/role.guard';
import { LoginComponent } from './pages/login/login.component';
import { RegisterComponent } from './pages/register/register.component';
import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { VerificationWizardComponent } from './pages/verification-wizard/verification-wizard.component';
import { VerificationDetailComponent } from './pages/verification-detail/verification-detail.component';
import { OperatorDashboardComponent } from './pages/operator-dashboard/operator-dashboard.component';
import { AdminDashboardComponent } from './pages/admin-dashboard/admin-dashboard.component';

const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'dashboard', component: DashboardComponent, canActivate: [AuthGuard] },
  { path: 'verify/new', component: VerificationWizardComponent, canActivate: [AuthGuard] },
  { path: 'verify/:id', component: VerificationDetailComponent, canActivate: [AuthGuard] },
  { path: 'operator', component: OperatorDashboardComponent, canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['OPERATOR', 'ADMIN'] } },
  { path: 'admin', component: AdminDashboardComponent, canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['OPERATOR', 'ADMIN'] } },
  { path: '**', redirectTo: '/dashboard' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {}
