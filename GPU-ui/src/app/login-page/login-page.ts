import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Component({
  imports: [FormsModule, RouterLink],
  selector: 'app-login-page',
  styleUrl: './login-page.css',
  templateUrl: './login-page.html',
})
export class LoginPage {
  email = '';
  password = '';
  errorMessage = '';
  registrationMessage = '';
  isSubmitting = false;

  constructor(
    private readonly router: Router,
    private readonly auth: AuthService,
    route: ActivatedRoute,
  ) {
    this.email = route.snapshot.queryParamMap.get('email') ?? '';
    if (route.snapshot.queryParamMap.has('registered')) {
      this.registrationMessage = 'Registration successful. Log in with your new account.';
    }
  }

  submit(): void {
    this.errorMessage = '';
    this.isSubmitting = true;
    this.auth.login(this.email, this.password).subscribe({
      next: () => void this.router.navigate(['/dashboard']),
      error: () => {
        this.auth.logout();
        this.errorMessage = 'Login failed. Check your email and password, then try again.';
        this.isSubmitting = false;
      },
      complete: () => this.isSubmitting = false,
    });
  }
}
