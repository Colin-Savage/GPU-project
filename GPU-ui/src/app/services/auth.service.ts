import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { map, Observable, tap } from 'rxjs';

interface LoginResponse {
  token: string;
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

  logout(): void {
    sessionStorage.removeItem(this.tokenKey);
  }
}
