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
    const token = this.token;
    if (!token) {
      return null;
    }

    try {
      const payload = token.split('.')[1];
      if (!payload) {
        return null;
      }

      const base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
      const bytes = Uint8Array.from(atob(base64.padEnd(Math.ceil(base64.length / 4) * 4, '=')), (char) => char.charCodeAt(0));
      const claims: unknown = JSON.parse(new TextDecoder().decode(bytes));
      if (typeof claims !== 'object' || claims === null || !('sub' in claims) || typeof claims.sub !== 'string') {
        return null;
      }

      return claims.sub.trim() || null;
    } catch {
      return null;
    }
  }

  get userProfile(): UserProfile | null {
    const token = this.token;
    if (!token) {
      return null;
    }

    try {
      const payload = token.split('.')[1];
      if (!payload) {
        return null;
      }

      const base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
      const bytes = Uint8Array.from(atob(base64.padEnd(Math.ceil(base64.length / 4) * 4, '=')), (char) => char.charCodeAt(0));
      const claims: unknown = JSON.parse(new TextDecoder().decode(bytes));
      if (typeof claims !== 'object' || claims === null || !('firstName' in claims) || !('lastName' in claims)) {
        return null;
      }

      const { firstName, lastName } = claims;
      if (typeof firstName !== 'string' || typeof lastName !== 'string' || !firstName.trim() || !lastName.trim()) {
        return null;
      }

      return { firstName: firstName.trim(), lastName: lastName.trim() };
    } catch {
      return null;
    }
  }

  logout(): void {
    sessionStorage.removeItem(this.tokenKey);
  }
}
