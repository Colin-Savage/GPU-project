import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { ChangeDetectorRef } from '@angular/core';
import { WelcomePanel } from '../welcome-panel/welcome-panel';
import { PasswordResetService } from '../services/password-reset.service';

@Component({
  imports: [FormsModule, RouterLink, WelcomePanel],
  selector: 'app-login-page',
  styleUrl: './login-page.css',
  templateUrl: './login-page.html',
})
export class LoginPage {
  email = '';
  password = '';
  passwordVisible = false;
  errorMessage = '';
  registrationMessage = '';
  passwordResetMessage = '';
  isSubmitting = false;
  isRequestingReset = false;
  resetMessage = '';

  constructor(
    private readonly router: Router,
    private readonly auth: AuthService,
    private readonly passwordReset: PasswordResetService,
    private readonly cdr: ChangeDetectorRef,
    route: ActivatedRoute,
  ) {
    // The "Log out" links route here without calling logout, so clear the session on arrival.
    this.auth.logout();
    this.email = route.snapshot.queryParamMap.get('email') ?? '';
    if (route.snapshot.queryParamMap.has('registered')) {
      this.registrationMessage = 'Good job, my little goose. Now you can log in. It\'s your first time, but don\'t be scared. I love taking new geese\'s firsts ~';
    }
    if (route.snapshot.queryParamMap.get('passwordReset') === 'success') {
      this.passwordResetMessage = 'Your password was reset successfully. Log in with your new password.';
    }
  }

  togglePasswordVisibility(input: HTMLInputElement): void {
    const selectionStart = input.selectionStart;
    const selectionEnd = input.selectionEnd;
    this.passwordVisible = !this.passwordVisible;
    input.focus();
    if (selectionStart !== null && selectionEnd !== null) {
      input.setSelectionRange(selectionStart, selectionEnd);
    }
  }

  submit(): void {
    this.errorMessage = '';
    this.isSubmitting = true;
    this.auth.login(this.email, this.password).subscribe({
      next: () => {
        const role = this.auth.userRole;
        const destination = role === 'SUPPORT'
          ?           ['/support']
          : role === 'COMPLIANCE'
                      ? ['/compliance']
            : role === 'COMMERCIAL'
                        ? ['/commercial']
              : ['/dashboard'];
        void this.router.navigate(destination);
      },
      error: () => {
        this.auth.logout();
        this.errorMessage = 'Login failed. Check your email and password, then try again.';
        this.isSubmitting = false;
        this.cdr.markForCheck();
      },
      complete: () => this.isSubmitting = false,
    });
  }

  requestPasswordReset(): void {
    this.errorMessage = '';
    this.resetMessage = '';
    if (!this.email.trim()) {
      this.errorMessage = 'Enter your email address first.';
      return;
    }

    this.isRequestingReset = true;
    this.passwordReset.requestCode(this.email.trim()).subscribe({
      next: (response) => {
        this.isRequestingReset = false;
        this.resetMessage = response.message;
        this.cdr.markForCheck();
        void this.router.navigate(['/reset-pass'], { queryParams: { email: this.email.trim() } });
      },
      error: (error: { status?: number; error?: unknown }) => {
        this.isRequestingReset = false;
        this.errorMessage = error.status === 404
          ? 'No user with that email was found.'
          : 'Password reset email is temporarily unavailable. Please try again later.';
        this.cdr.markForCheck();
      },
    });
  }
}
