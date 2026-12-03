import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { PasswordResetService } from '../services/password-reset.service';

@Component({
  imports: [FormsModule, RouterLink],
  selector: 'app-reset-pass',
  styleUrl: './reset-pass.css',
  templateUrl: './reset-pass.html',
})
export class ResetPass {
  private readonly cdr = inject(ChangeDetectorRef);
  email = '';
  code = '';
  password = '';
  confirmPassword = '';
  errorMessage = '';
  isSubmitting = false;

  constructor(
    route: ActivatedRoute,
    private readonly router: Router,
    private readonly resetService: PasswordResetService,
  ) {
    this.email = route.snapshot.queryParamMap.get('email') ?? '';
  }

  submit(): void {
    this.errorMessage = '';
    if (this.password.length < 8) {
      this.errorMessage = 'Password must be at least 8 characters.';
      return;
    }
    if (this.password !== this.confirmPassword) {
      this.errorMessage = 'The passwords do not match.';
      return;
    }

    this.isSubmitting = true;
    this.resetService.resetPassword(this.email, this.code, this.password).subscribe({
      next: () => {
        void this.router.navigate(['/login'], {
          queryParams: { email: this.email.trim(), passwordReset: 'success' },
        });
      },
      error: (error: { error?: { message?: string } }) => {
        this.errorMessage = error.error?.message ?? 'Could not reset the password. Request a new code and try again.';
        this.isSubmitting = false;
        this.cdr.markForCheck();
      },
    });
  }
}
