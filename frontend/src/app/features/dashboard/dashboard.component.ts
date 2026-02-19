import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../../core/services/auth.service';

/**
 * DashboardComponent - Shows stats for logged-in user's tenant
 * Flow: Load -> GET /api/dashboard/stats with JWT in Authorization header -> Display stats
 * Protected by AuthGuard; requires valid JWT in localStorage
 */
interface DashboardStatistics {
  totalAlerts: number;
  lowCount: number;
  mediumCount: number;
  highCount: number;
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit {
  stats: DashboardStatistics | null = null;
  errorMessage = '';
  loading = true;

  private readonly apiBase = 'http://localhost:8080/api';

  constructor(
    private http: HttpClient,
    private auth: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    console.log('[DashboardComponent] Component initialized');
    console.log('[DashboardComponent] Current route:', window.location.pathname);
    this.loadStats();
  }

  private loadStats(): void {
    const isAuth = this.auth.isAuthenticated();
    const token = this.auth.getToken();
    
    console.log('[DashboardComponent] Loading stats...');
    console.log('[DashboardComponent] Is authenticated:', isAuth);
    console.log('[DashboardComponent] Token exists:', token ? 'Yes' : 'No');

    if (!isAuth) {
      console.log('[DashboardComponent] Not authenticated - redirecting to /login');
      this.router.navigate(['/login']).then(
        (success) => console.log('[DashboardComponent] Redirect to login:', success ? 'SUCCESS' : 'FAILED')
      );
      return;
    }

    console.log('[DashboardComponent] Fetching dashboard stats from:', `${this.apiBase}/dashboard/stats`);
    
    // JWT is added automatically by authInterceptor
    this.http.get<DashboardStatistics>(`${this.apiBase}/dashboard/stats`).subscribe({
      next: (data) => {
        console.log('[DashboardComponent] Stats loaded successfully:', data);
        this.stats = data;
        this.loading = false;
      },
      error: (err) => {
        console.error('[DashboardComponent] Error loading stats:', err);
        this.loading = false;
        this.errorMessage = err?.error?.message || err?.message || 'Failed to load dashboard.';
      }
    });
  }

  logout(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
