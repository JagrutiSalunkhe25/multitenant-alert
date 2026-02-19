import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

/**
 * Route configuration:
 * - /login, /register: Public (no auth)
 * - /dashboard: Protected by AuthGuard (requires JWT in localStorage)
 * 
 * Using lazy loading with loadComponent for better performance
 */
export const routes: Routes = [
  { 
    path: '', 
    redirectTo: '/login', 
    pathMatch: 'full' 
  },
  { 
    path: 'login', 
    loadComponent: () => import('./features/auth/login/login.component').then(m => m.LoginComponent)
  },
  { 
    path: 'register', 
    loadComponent: () => import('./features/auth/register/register.component').then(m => m.RegisterComponent)
  },
  { 
    path: 'dashboard', 
    loadComponent: () => import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent), 
    canActivate: [authGuard] 
  },
  { 
    path: '**', 
    redirectTo: '/login' 
  }
];
