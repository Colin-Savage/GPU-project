import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { map, Observable, tap } from 'rxjs';

interface LoginResponse {
  token: string;
}

export interface UserProfile {
  firstName: string;
  lastName: string;
}

export type UserRole = 'CUSTOMER' | 'SUPPORT' | 'OPERATIONS' | 'COMMERCIAL' | 'COMPLIANCE';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly authUrl = 'http://localhost:8081/auth/login';
  private readonly tokenKey = 'northstar.jwt';

  constructor(private readonly http: HttpClient) {}

  login(email: string, password: string): Observable<void> {
    return this.http.post<LoginResponse>(this.authUrl, { email, password }).pipe(
      tap(({ token }) => sessionStorage.setItem(this.tokenKey, token)),
      map(() => undefined),
    );
  }

  get token(): string | null {
    return sessionStorage.getItem(this.tokenKey);
  }

  get userEmail(): string | null {
    const subject = this.claims?.['sub'];
    return typeof subject === 'string' ? subject.trim() || null : null;
  }

  get userProfile(): UserProfile | null {
    const firstName = this.claims?.['firstName'];
    const lastName = this.claims?.['lastName'];
    if (typeof firstName !== 'string' || typeof lastName !== 'string' || !firstName.trim() || !lastName.trim()) {
      return null;
    }

    return { firstName: firstName.trim(), lastName: lastName.trim() };
  }

  get userRole(): UserRole | null {
    const roles = this.claims?.['roles'];
    const role = Array.isArray(roles) ? roles[0] : null;

    return role === 'CUSTOMER'
      || role === 'SUPPORT'
      || role === 'OPERATIONS'
      || role === 'COMMERCIAL'
      || role === 'COMPLIANCE'
      ? role
      : null;
  }

  logout(): void {
    sessionStorage.removeItem(this.tokenKey);
  }

  private get claims(): Record<string, unknown> | null {
    const payload = this.token?.split('.')[1];
    if (!payload) {
      return null;
    }

    try {
      const base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
      const bytes = Uint8Array.from(atob(base64.padEnd(Math.ceil(base64.length / 4) * 4, '=')), (char) => char.charCodeAt(0));
      const claims: unknown = JSON.parse(new TextDecoder().decode(bytes));
      return typeof claims === 'object' && claims !== null && !Array.isArray(claims)
        ? claims as Record<string, unknown>
        : null;
    } catch {
      return null;
    }
  }
}
