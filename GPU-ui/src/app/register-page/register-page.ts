import { Component } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { CustomerService } from '../services/customer.service';
import { ChangeDetectorRef } from '@angular/core';
import { WelcomePanel } from '../welcome-panel/welcome-panel';
@Component({
  imports: [FormsModule, RouterLink, WelcomePanel],
  selector: 'app-register-page',
  styleUrl: './register-page.css',
  templateUrl: './register-page.html',
})
export class RegisterPage {
  readonly roles = [
    { label: 'Customer', value: 'CUSTOMER' },
    { label: 'Support', value: 'SUPPORT' },
    { label: 'Commercial', value: 'COMMERCIAL' },
    { label: 'Compliance', value: 'COMPLIANCE' },
  ] as const;
  firstName = '';
  lastName = '';
  email = '';
  password = '';
  passwordVisible = false;
  selectedRole: (typeof this.roles)[number]['value'] | '' = '';
  errorMessage = '';
  isSubmitting = false;

  constructor(
    private readonly customers: CustomerService,
    private readonly router: Router,
    private readonly cdr: ChangeDetectorRef,
  ) {}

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
    if (this.password.length < 8) {
      this.errorMessage = 'Password must be at least 8 characters.';
      return;
    }
    if (!this.selectedRole) {
      this.errorMessage = 'Select one role to continue.';
      return;
    }

    this.isSubmitting = true;
    this.customers.createCustomer({
      firstName: this.firstName,
      lastName: this.lastName,
      email: this.email,
      password: this.password,
      role: this.selectedRole,
    }).subscribe({
      next: (customer) => {
        void this.router.navigate(['/login'], {
          queryParams: { registered: '1', email: this.email },
        });
      },
      error: (error: unknown) => {
        this.errorMessage = error instanceof HttpErrorResponse
          ? error.status === 0
            ? 'Could not reach the server. Check that the backend is running and try again.'
            : `Registration failed (${error.status}). Check the submitted details; the email may already be registered.`
          : 'Registration failed. Check the submitted details and try again.';
        this.isSubmitting = false;
        this.cdr.markForCheck();
      },
      complete: () => this.isSubmitting = false,
    });
  }
}
