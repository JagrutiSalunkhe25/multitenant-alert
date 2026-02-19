import { inject } from '@angular/core';
import { Router, type CanActivateFn } from '@angular/router';
import { AuthService } from '../services/auth.service';

/**
 * AuthGuard - Protects routes that require authentication
 * Flow: Before activating route -> Check if JWT exists in localStorage -> Allow or redirect to /login
 */
export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const isAuth = auth.isAuthenticated();
  const token = auth.getToken();
  
  console.log('[AuthGuard] Checking authentication...');
  console.log('[AuthGuard] Token exists:', token ? 'Yes' : 'No');
  console.log('[AuthGuard] Is authenticated:', isAuth);

  if (isAuth) {
    console.log('[AuthGuard] Access granted to protected route');
    return true;
  }

  console.log('[AuthGuard] Access denied - redirecting to /login');
  router.navigate(['/login']);
  return false;
};
