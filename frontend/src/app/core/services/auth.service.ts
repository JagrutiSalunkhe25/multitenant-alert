import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

/**
 * AuthService - Handles authentication with Spring Boot backend
 * Flow: Login/Register -> JWT returned -> Stored in localStorage -> Used in AuthGuard & HTTP interceptors
 */

// Backend returns plain string token for login; register returns void
const AUTH_BASE_URL = 'http://localhost:8080/api/auth';
const TOKEN_KEY = 'jwt_token';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
  role: 'ADMIN' | 'USER';
  tenantId: number;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  constructor(private http: HttpClient) {}

  /**
   * Login: POST to /api/auth/login
   * On success: stores JWT in localStorage, returns token
   */
  login(credentials: LoginRequest): Observable<string> {
    console.log('[AuthService] Login request to:', AUTH_BASE_URL + '/login');
    return this.http.post(AUTH_BASE_URL + '/login', credentials, {
      responseType: 'text'  // Backend returns raw string, not JSON
    }).pipe(
      tap((token) => {
        console.log('[AuthService] Login response received, token length:', token?.length || 0);
        this.setToken(token);
      })
    );
  }

  /**
   * Register: POST to /api/auth/register
   * Creates new user; no token returned (user must login after)
   */
  register(data: RegisterRequest): Observable<void> {
    return this.http.post<void>(AUTH_BASE_URL + '/register', data);
  }

  /** Store JWT in localStorage for persistence across page reloads */
  setToken(token: string): void {
    console.log('[AuthService] Storing token in localStorage');
    if (!token || token.trim().length === 0) {
      console.error('[AuthService] ERROR: Attempted to store empty token!');
      return;
    }
    localStorage.setItem(TOKEN_KEY, token);
    console.log('[AuthService] Token stored successfully. Token length:', token.length);
    console.log('[AuthService] Verification - token retrieved:', this.getToken() ? 'Success' : 'FAILED');
  }

  /** Retrieve JWT from localStorage */
  getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  /** Remove JWT (logout) */
  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
  }

  /** Check if user is authenticated (has valid JWT in localStorage) */
  isAuthenticated(): boolean {
    const token = this.getToken();
    return !!token && token.length > 0;
  }
}
