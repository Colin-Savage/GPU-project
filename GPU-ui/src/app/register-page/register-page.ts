import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { CustomerService } from '../services/customer.service';

@Component({
  imports: [FormsModule, RouterLink],
  selector: 'app-register-page',
  styleUrl: './register-page.css',
  templateUrl: './register-page.html',
})
export class RegisterPage {
  firstName = '';
  lastName = '';
  email = '';
  password = '';
  errorMessage = '';
  successMessage = '';
  isSubmitting = false;

  constructor(private readonly customers: CustomerService) {}

  submit(): void {
    this.errorMessage = '';
    this.successMessage = '';
    this.isSubmitting = true;
    this.customers.createCustomer({
      firstName: this.firstName,
      lastName: this.lastName,
      email: this.email,
      password: this.password,
      role: 'CUSTOMER',
    }).subscribe({
      next: (customer) => {
        this.successMessage = `Customer created successfully (ID ${customer.customerId}).`;
        this.firstName = '';
        this.lastName = '';
        this.email = '';
        this.password = '';
      },
      error: (error: unknown) => {
        this.errorMessage = error instanceof Error
          ? error.message
          : 'Customer creation failed. Check the API, JWT, and submitted details.';
      },
      complete: () => this.isSubmitting = false,
    });
  }
}
