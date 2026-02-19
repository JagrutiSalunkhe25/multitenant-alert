import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

/**
 * RegisterComponent - User registration form
 * Flow: Submit -> AuthService.register() -> Redirect to /login (user must login after)
 */
@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './register.component.html',
  styleUrl: './register.component.css'
})
export class RegisterComponent {
  registerForm: FormGroup;
  errorMessage = '';
  successMessage = '';
  loading = false;

  constructor(
    private fb: FormBuilder,
    private auth: AuthService,
    private router: Router
  ) {
    this.registerForm = this.fb.nonNullable.group({
      name: ['', [Validators.required, Validators.maxLength(255)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(255)]],
      password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(255)]],
      role: ['USER' as 'ADMIN' | 'USER', Validators.required],
      tenantId: [1, [Validators.required, Validators.min(1)]]
    });
  }

  onSubmit(): void {
    if (this.registerForm.invalid || this.loading) {
      console.log('[RegisterComponent] Form invalid or already loading');
      return;
    }

    this.loading = true;
    this.errorMessage = '';
    this.successMessage = '';

    const registerData = this.registerForm.getRawValue();
    console.log('[RegisterComponent] Attempting registration for:', registerData.email);

    this.auth.register(registerData).subscribe({
      next: () => {
        console.log('[RegisterComponent] Registration successful');
        this.successMessage = 'Registration successful! Redirecting to login...';
        this.loading = false;
        
        // Navigate after showing success message
        setTimeout(() => {
          console.log('[RegisterComponent] Navigating to /login...');
          this.router.navigate(['/login']).then(
            (success) => {
              console.log('[RegisterComponent] Navigation result:', success ? 'SUCCESS' : 'FAILED');
              if (!success) {
                console.error('[RegisterComponent] Navigation failed!');
                this.errorMessage = 'Registration successful but navigation failed. Please go to login page manually.';
                this.successMessage = '';
              }
            },
            (error) => {
              console.error('[RegisterComponent] Navigation error:', error);
              this.errorMessage = 'Registration successful but navigation error occurred.';
              this.successMessage = '';
            }
          );
        }, 1500);
      },
      error: (err) => {
        console.error('[RegisterComponent] Registration error:', err);
        this.loading = false;
        this.errorMessage = err?.error?.message || err?.message || 'Registration failed.';
      }
    });
  }
}
