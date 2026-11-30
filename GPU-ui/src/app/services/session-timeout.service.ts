import { Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from './auth.service';

const IDLE_LIMIT_MS = 5 * 60 * 1000;
const WARNING_SECONDS = 20;
const ACTIVITY_EVENTS = ['click', 'keydown', 'input'];

@Injectable({ providedIn: 'root' })
export class SessionTimeoutService {
  readonly secondsLeft = signal<number | null>(null);

  private idleTimer?: ReturnType<typeof setTimeout>;
  private countdownTimer?: ReturnType<typeof setInterval>;

  constructor(
    private readonly auth: AuthService,
    private readonly router: Router,
  ) {
    ACTIVITY_EVENTS.forEach((name) => document.addEventListener(name, () => this.onActivity(), true));
    this.restart();
  }

  // Ignore activity while the warning is showing; only the popup buttons decide.
  private onActivity(): void {
    if (this.secondsLeft() === null) {
      this.restart();
    }
  }

  restart(): void {
    this.clearTimers();
    this.secondsLeft.set(null);
    this.idleTimer = setTimeout(() => this.startCountdown(), IDLE_LIMIT_MS);
  }

  startCountdown(): void {
    if (!this.auth.token) {
      this.restart();
      return;
    }
    this.clearTimers();
    this.secondsLeft.set(WARNING_SECONDS);
    this.countdownTimer = setInterval(() => {
      const next = (this.secondsLeft() ?? 0) - 1;
      if (next <= 0) {
        this.logout();
      } else {
        this.secondsLeft.set(next);
      }
    }, 1000);
  }

  logout(): void {
    this.auth.logout();
    this.restart();
    void this.router.navigate(['/login']);
  }

  private clearTimers(): void {
    clearTimeout(this.idleTimer);
    clearInterval(this.countdownTimer);
  }
}
