import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { AuthService } from './auth.service';

export interface CreateCustomerRequest {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  role: 'CUSTOMER';
}

export interface CreateCustomerResponse {
  customerId: number;
  email: string;
  createdAt: string;
  accountStatus: string;
  role: string;
}

@Injectable({ providedIn: 'root' })
export class CustomerService {
  private readonly customerUrl = 'http://localhost:8081/customer';

  constructor(
    private readonly http: HttpClient,
    private readonly auth: AuthService,
  ) {}

  createCustomer(customer: CreateCustomerRequest): Observable<CreateCustomerResponse> {
    const token = this.auth.token;
    if (!token) {
      return throwError(() => new Error('Please log in before creating a customer.'));
    }

    const headers = new HttpHeaders({ Authorization: `Bearer ${token}` });
    return this.http.post<CreateCustomerResponse>(this.customerUrl, customer, { headers });
  }
}
