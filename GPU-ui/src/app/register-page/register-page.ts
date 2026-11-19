import { Component } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { CustomerService } from '../services/customer.service';
import { ChangeDetectorRef } from '@angular/core';
@Component({
  imports: [FormsModule, RouterLink],
  selector: 'app-register-page',
  styleUrl: './register-page.css',
  templateUrl: './register-page.html',
})
export class RegisterPage {
  readonly roles = [
    { label: 'Customer', value: 'CUSTOMER' },
    { label: 'Support', value: 'SUPPORT' },
    { label: 'Operations', value: 'OPERATIONS' },
    { label: 'Commercial', value: 'COMMERCIAL' },
    { label: 'Compliance', value: 'COMPLIANCE' },
  ] as const;
  firstName = '';
  lastName = '';
  email = '';
  password = '';
  selectedRole: (typeof this.roles)[number]['value'] | '' = '';
  errorMessage = '';
  isSubmitting = false;

  constructor(
    private readonly customers: CustomerService,
    private readonly router: Router,
    private readonly cdr: ChangeDetectorRef,
  ) {}

  submit(): void {
    this.errorMessage = '';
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

  selectRole(role: (typeof this.roles)[number]['value'], event: Event): void {
    this.selectedRole = (event.target as HTMLInputElement).checked ? role : '';
  }
}
