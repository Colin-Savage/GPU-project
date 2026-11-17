import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { map, Observable, tap } from 'rxjs';

interface LoginResponse {
  token: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly authUrl = 'http://localhost:4000';
  private readonly tokenKey = 'northstar.jwt';

  constructor(private readonly http: HttpClient) {}

  login(username: string, password: string): Observable<void> {
    return this.http.post<LoginResponse>(`${this.authUrl}/login`, { username, password }).pipe(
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
