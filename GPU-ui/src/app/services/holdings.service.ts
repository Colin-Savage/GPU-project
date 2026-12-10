import { HttpClient, HttpHeaders, HttpResponse } from '@angular/common/http';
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
  instrumentName?: string;
  exchange?: string;
  currency?: string;
  assetClass: string;
}

export interface MarketCandle {
  date: string;
  open: number;
  high: number;
  low: number;
  close: number;
  adjclose?: number;
  volume?: number;
  synthetic?: boolean;
}

export interface OrderLogEntry {
  orderLogId: number;
  userId: number;
  instrumentId: number;
  status: 'SUBMITTED' | 'ACCEPTED' | 'FILLED' | 'REJECTED';
  reason: string | null;
  side: 'BUY' | 'SELL';
  quantity: number;
  submittedAt: string;
  executedAt: string | null;
  price: number;
}

export interface OrderRequest {
  userId: number;
  instrumentId: number;
  side: 'BUY' | 'SELL';
  quantity: number;
  price: number;
}

export interface CustomerIdentity {
  clientId: number;
  cash: number;
}

@Injectable({ providedIn: 'root' })
export class HoldingsService {
  private readonly apiUrl = '/api';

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

  getCustomerById(userId: number): Observable<CustomerIdentity> {
    return this.http.get<CustomerIdentity>(`${this.apiUrl}/customer/${userId}`, {
      headers: this.authorizationHeaders,
    });
  }

  getHoldings(userId: number): Observable<Holding[]> {
    return this.http.get<Holding[]>(`${this.apiUrl}/holdings/${userId}`, {
      headers: this.authorizationHeaders,
    });
  }

  getLastDayPortfolioValue(userId: number): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/holdings/customer/${userId}/last-day-portfolio-value`, {
      headers: this.authorizationHeaders,
    });
  }

  getPercentChange(userId: number): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/holdings/customer/${userId}/percent-change`, {
      headers: this.authorizationHeaders,
    });
  }

  setLastDayPortfolioValue(userId: number, value: number): Observable<number> {
    return this.http.put<number>(`${this.apiUrl}/holdings/customer/${userId}/last-day-portfolio-value`, value, {
      headers: this.authorizationHeaders,
    });
  }

  getPortfolioValue(userId: number): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/holdings/value/${userId}`, {
      headers: this.authorizationHeaders,
    });
  }

  getOrderHistory(userId: number): Observable<OrderLogEntry[]> {
    return this.http.get<OrderLogEntry[]>(`${this.apiUrl}/logs/history/${userId}`, {
      headers: this.authorizationHeaders,
    });
  }

  getQuotes(symbols: string[]): Observable<unknown> {
    return this.http.get<unknown>(
      `${this.apiUrl}/fauxnance/quotes/${symbols.map(encodeURIComponent).join(',')}`,
      { headers: this.authorizationHeaders },
    );
  }

  getQuote(symbol: string): Observable<Record<string, unknown>> {
    return this.http.get<Record<string, unknown>>(
      `${this.apiUrl}/fauxnance/quote/${encodeURIComponent(symbol)}`,
      { headers: this.authorizationHeaders },
    );
  }

  getCandles(symbol: string): Observable<unknown> {
    return this.http.get<unknown>(
      `${this.apiUrl}/fauxnance/candles/${encodeURIComponent(symbol)}`,
      { headers: this.authorizationHeaders },
    );
  }

  getInstruments(): Observable<Instrument[]> {
    return this.http.get<Instrument[]>(`${this.apiUrl}/instruments`, {
      headers: this.authorizationHeaders,
    });
  }

  addCash(userId: number): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/holdings/add-cash/${userId}`, null, {
      headers: this.authorizationHeaders,
    });
  }

  placeOrder(side: 'BUY' | 'SELL', order: OrderRequest): Observable<HttpResponse<OrderLogEntry>> {
    const path = side === 'BUY' ? 'buy' : 'sell';
    return this.http.post<OrderLogEntry>(`${this.apiUrl}/holdings/${path}`, order, {
      headers: this.authorizationHeaders,
      observe: 'response',
    });
  }

  private get authorizationHeaders(): HttpHeaders {
    const token = this.auth.token;
    return token ? new HttpHeaders({ Authorization: `Bearer ${token}` }) : new HttpHeaders();
  }
}
