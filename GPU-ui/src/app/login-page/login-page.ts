import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Component({
  imports: [FormsModule, RouterLink],
  selector: 'app-login-page',
  styleUrl: './login-page.css',
  templateUrl: './login-page.html',
})
export class LoginPage {
  username = '';
  password = '';
  errorMessage = '';
  isSubmitting = false;

  constructor(
    private readonly router: Router,
    private readonly auth: AuthService,
  ) {}

  submit(): void {
    this.errorMessage = '';
    this.isSubmitting = true;
    this.auth.login(this.username, this.password).subscribe({
      next: () => void this.router.navigate(['/dashboard']),
      error: () => {
        this.errorMessage = 'Login failed. Check the auth stub is running and verify your credentials.';
        this.isSubmitting = false;
      },
      complete: () => this.isSubmitting = false,
    });
  }
}
