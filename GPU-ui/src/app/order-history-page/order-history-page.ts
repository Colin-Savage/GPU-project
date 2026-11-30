import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin, switchMap } from 'rxjs';
import { AccountChip } from '../account-chip/account-chip';
import { AuthService } from '../services/auth.service';
import { HoldingsService, OrderLogEntry } from '../services/holdings.service';
import { WorkspaceNav } from '../workspace-nav/workspace-nav';

interface OrderRow extends OrderLogEntry {
  symbol: string;
}

@Component({
  imports: [RouterLink, AccountChip, WorkspaceNav, DatePipe, CurrencyPipe],
  selector: 'app-order-history-page',
  styleUrl: './order-history-page.css',
  templateUrl: './order-history-page.html',
})
export class OrderHistoryPage implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly holdingsService = inject(HoldingsService);

  readonly orders = signal<OrderRow[]>([]);
  readonly isLoading = signal(true);
  readonly errorMessage = signal('');

  ngOnInit(): void {
    const email = this.auth.userEmail;
    if (!email) {
      this.fail();
      return;
    }

    this.holdingsService.getCustomerByEmail(email).pipe(
      switchMap((customer) => forkJoin({
        history: this.holdingsService.getOrderHistory(customer.clientId),
        instruments: this.holdingsService.getInstruments(),
      })),
    ).subscribe({
      next: ({ history, instruments }) => {
        const symbols = new Map(instruments.map((instrument) => [instrument.instrumentId, instrument.symbol]));
        const rows = history
          .map((order) => ({ ...order, symbol: symbols.get(order.instrumentId) ?? `Instrument ${order.instrumentId}` }))
          .sort((a, b) => new Date(b.submittedAt).getTime() - new Date(a.submittedAt).getTime());
        this.orders.set(rows);
        this.isLoading.set(false);
      },
      error: () => this.fail(),
    });
  }

  formatReason(reason: string | null): string {
    return reason ? reason.replaceAll('_', ' ').toLowerCase() : '';
  }

  private fail(): void {
    this.errorMessage.set('Your order history could not be loaded. Please try again later.');
    this.isLoading.set(false);
  }
}
