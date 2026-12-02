import { Injectable, signal } from '@angular/core';

export const DEV_CASH_AMOUNT = 10000;

/** Front-end-only cash bonus for the dev tools; it is never sent to the backend and resets on reload. */
@Injectable({ providedIn: 'root' })
export class DevCashService {
  readonly bonus = signal(0);

  addMoney(): void {
    this.bonus.update((current) => current + DEV_CASH_AMOUNT);
  }
}
