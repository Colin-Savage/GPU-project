import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { Holding, Instrument, OrderLogEntry } from './holdings.service';

export interface AdminCustomer {
  clientId: number;
  firstName: string;
  lastName: string;
  email: string;
  role?: string;
  createdAt: string;
}

@Injectable({ providedIn: 'root' })
export class CommercialService {
  private readonly apiUrl = '/api';
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);

  getAllCustomers(): Observable<AdminCustomer[]> {
    return this.http.get<AdminCustomer[]>(`${this.apiUrl}/analyst/all-customers`, { headers: this.headers });
  }

  getAllLogs(): Observable<OrderLogEntry[]> {
    return this.http.get<OrderLogEntry[]>(`${this.apiUrl}/analyst/all-logs`, { headers: this.headers });
  }

  refreshDatabase(): Observable<unknown> {
    return this.http.put(`${this.apiUrl}/analyst/update-database`, null, { headers: this.headers });
  }

  getInstruments(): Observable<Instrument[]> {
    return this.http.get<Instrument[]>(`${this.apiUrl}/analyst/all-instruments`, { headers: this.headers });
  }

  getHoldings(userId: number): Observable<Holding[]> {
    return this.http.get<Holding[]>(`${this.apiUrl}/analyst/holdings/${userId}`, { headers: this.headers });
  }

  getQuotes(symbols: string[]): Observable<unknown> {
    return this.http.get<unknown>(
      `${this.apiUrl}/fauxnance/quotes/${symbols.map(encodeURIComponent).join(',')}`,
      { headers: this.headers },
    );
  }

  private get headers(): HttpHeaders {
    const token = this.auth.token;
    return token ? new HttpHeaders({ Authorization: `Bearer ${token}` }) : new HttpHeaders();
  }
}
