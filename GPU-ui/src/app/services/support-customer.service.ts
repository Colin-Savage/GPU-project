import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';

export interface SupportCustomer {
  userId: number;
  firstName: string;
  lastName: string;
  email: string;
  accountStatus: 'ACTIVE' | 'SUSPENDED' | 'CLOSED' | 'PENDING';
}

@Injectable({ providedIn: 'root' })
export class SupportCustomerService {
  private readonly searchUrl = '/api/customer/search';

  constructor(
    private readonly http: HttpClient,
    private readonly auth: AuthService,
  ) {}

  search(query: string): Observable<SupportCustomer[]> {
    const token = this.auth.token;
    const headers = token ? new HttpHeaders({ Authorization: `Bearer ${token}` }) : new HttpHeaders();
    const params = new HttpParams().set('query', query);
    return this.http.get<SupportCustomer[]>(this.searchUrl, { headers, params });
  }
}
