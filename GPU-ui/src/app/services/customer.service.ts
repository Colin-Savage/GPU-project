import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface CreateCustomerRequest {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  role: 'CUSTOMER' | 'SUPPORT' | 'OPERATIONS' | 'COMMERCIAL' | 'COMPLIANCE';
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

  constructor(private readonly http: HttpClient) {}

  createCustomer(customer: CreateCustomerRequest): Observable<CreateCustomerResponse> {
    return this.http.post<CreateCustomerResponse>(this.customerUrl, customer);
  }
}
