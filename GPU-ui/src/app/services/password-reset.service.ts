import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface PasswordResetMessage {
  message: string;
}

@Injectable({ providedIn: 'root' })
export class PasswordResetService {
  private readonly baseUrl = '/api/auth/password-reset';

  constructor(private readonly http: HttpClient) {}

  requestCode(email: string): Observable<PasswordResetMessage> {
    return this.http.post<PasswordResetMessage>(`${this.baseUrl}/request`, { email });
  }

  resetPassword(email: string, code: string, password: string): Observable<PasswordResetMessage> {
    return this.http.post<PasswordResetMessage>(`${this.baseUrl}/confirm`, { email, code, password });
  }
}
