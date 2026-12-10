import { Injectable, inject } from '@angular/core';
import { Subject, switchMap } from 'rxjs';
import { AuthService } from './auth.service';
import { HoldingsService } from './holdings.service';

/** Dev-only: stores the signed-in user's current portfolio value (holdings + cash) as their last-day value. */
@Injectable({ providedIn: 'root' })
export class EndDayService {
  private readonly auth = inject(AuthService);
  private readonly holdingsService = inject(HoldingsService);
  private readonly added = new Subject<void>();
  private isEnding = false;

  readonly cashAdded$ = this.added.asObservable();

  setLastDayPortfolioValue(): void {
    const email = this.auth.userEmail;
    if (!email || this.isEnding) {
      return;
    }
    this.isEnding = true;
    this.holdingsService.getCustomerByEmail(email).pipe(
      switchMap((customer) => this.holdingsService.getPortfolioValue(customer.clientId).pipe(
        switchMap((holdings) =>
          this.holdingsService.setLastDayPortfolioValue(customer.clientId, holdings + customer.cash)),
      )),
    ).subscribe({
      next: () => {
        this.isEnding = false;
        this.added.next();
      },
      error: () => {
        this.isEnding = false;
        console.error('Could not end the day.');
      },
    });
  }
}
