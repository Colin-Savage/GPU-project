import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { ChangeDetectorRef } from '@angular/core';
import { WelcomePanel } from '../welcome-panel/welcome-panel';

@Component({
  imports: [FormsModule, RouterLink, WelcomePanel],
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
    private readonly cdr: ChangeDetectorRef,
    route: ActivatedRoute,
  ) {
    // The "Log out" links route here without calling logout, so clear the session on arrival.
    this.auth.logout();
    this.email = route.snapshot.queryParamMap.get('email') ?? '';
    if (route.snapshot.queryParamMap.has('registered')) {
      this.registrationMessage = 'Registration successful. Log in with your new account.';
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
}
