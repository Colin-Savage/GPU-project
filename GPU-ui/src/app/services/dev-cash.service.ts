import { Injectable, inject } from '@angular/core';
import { Subject, switchMap } from 'rxjs';
import { AuthService } from './auth.service';
import { HoldingsService } from './holdings.service';

/** Dev-only: asks the backend to credit the signed-in user, then tells pages to reload their balance. */
@Injectable({ providedIn: 'root' })
export class DevCashService {
  private readonly auth = inject(AuthService);
  private readonly holdingsService = inject(HoldingsService);
  private readonly added = new Subject<void>();
  private isAdding = false;

  readonly cashAdded$ = this.added.asObservable();

  addMoney(): void {
    const email = this.auth.userEmail;
    if (!email || this.isAdding) {
      return;
    }
    this.isAdding = true;
    this.holdingsService.getCustomerByEmail(email).pipe(
      switchMap((customer) => this.holdingsService.addCash(customer.clientId)),
    ).subscribe({
      next: () => {
        this.isAdding = false;
        this.added.next();
      },
      error: () => {
        this.isAdding = false;
        console.error('Could not add cash to the account.');
      },
    });
  }
}
