import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

/**
 * LoginComponent - User login form
 * Flow: Submit -> AuthService.login() -> JWT stored -> Redirect to /dashboard
 */
@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {
  loginForm: FormGroup;
  errorMessage = '';
  loading = false;

  constructor(
    private fb: FormBuilder,
    private auth: AuthService,
    private router: Router
  ) {
    this.loginForm = this.fb.nonNullable.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required]
    });
  }

  onSubmit(): void {
    if (this.loginForm.invalid || this.loading) {
      console.log('[LoginComponent] Form invalid or already loading');
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    const credentials = this.loginForm.getRawValue();
    console.log('[LoginComponent] Attempting login for:', credentials.email);

    this.auth.login(credentials).subscribe({
      next: (token) => {
        console.log('[LoginComponent] Login successful, token received:', token ? 'Token present' : 'No token');
        console.log('[LoginComponent] Token stored in localStorage:', this.auth.getToken() ? 'Yes' : 'No');
        console.log('[LoginComponent] Navigating to /dashboard...');
        
        // Ensure token is stored before navigation
        const storedToken = this.auth.getToken();
        if (!storedToken) {
          console.error('[LoginComponent] ERROR: Token not found in localStorage after login!');
          this.errorMessage = 'Login succeeded but token not stored. Please try again.';
          this.loading = false;
          return;
        }

        // Navigate to dashboard
        this.router.navigate(['/dashboard']).then(
          (success) => {
            console.log('[LoginComponent] Navigation result:', success ? 'SUCCESS' : 'FAILED');
            if (!success) {
              console.error('[LoginComponent] Navigation failed!');
              this.errorMessage = 'Login successful but navigation failed. Please refresh.';
              this.loading = false;
            }
          },
          (error) => {
            console.error('[LoginComponent] Navigation error:', error);
            this.errorMessage = 'Login successful but navigation error occurred.';
            this.loading = false;
          }
        );
      },
      error: (err) => {
        console.error('[LoginComponent] Login error:', err);
        this.loading = false;
        this.errorMessage = err?.error?.message || err?.message || 'Login failed. Check credentials.';
      }
    });
  }
}
