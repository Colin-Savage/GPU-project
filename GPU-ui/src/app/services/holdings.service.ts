import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';

export interface Holding {
  userId: number;
  instrumentId: number;
  quantity: number;
}

export interface Instrument {
  instrumentId: number;
  symbol: string;
  assetClass: string;
}

export interface CustomerIdentity {
  clientId: number;
  cash: number;
}

@Injectable({ providedIn: 'root' })
export class HoldingsService {
  private readonly apiUrl = 'http://localhost:8081';

  constructor(
    private readonly http: HttpClient,
    private readonly auth: AuthService,
  ) {}

  getCustomerByEmail(email: string): Observable<CustomerIdentity> {
    return this.http.get<CustomerIdentity>(
      `${this.apiUrl}/customer/email/${encodeURIComponent(email)}`,
      { headers: this.authorizationHeaders },
    );
  }

  getHoldings(userId: number): Observable<Holding[]> {
    return this.http.get<Holding[]>(`${this.apiUrl}/holdings/${userId}`, {
      headers: this.authorizationHeaders,
    });
  }

  getInstruments(): Observable<Instrument[]> {
    return this.http.get<Instrument[]>(`${this.apiUrl}/instruments`, {
      headers: this.authorizationHeaders,
    });
  }

  private get authorizationHeaders(): HttpHeaders {
    const token = this.auth.token;
    return token ? new HttpHeaders({ Authorization: `Bearer ${token}` }) : new HttpHeaders();
  }
}
