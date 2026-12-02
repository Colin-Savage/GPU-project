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
  instrumentName: string;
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
        const instrumentsById = new Map(instruments.map((instrument) => [instrument.instrumentId, instrument]));
        const rows = history
          .map((order) => ({
            ...order,
            symbol: instrumentsById.get(order.instrumentId)?.symbol ?? `Instrument ${order.instrumentId}`,
            instrumentName: instrumentsById.get(order.instrumentId)?.instrumentName ?? '',
          }))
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

  downloadCsv(): void {
    const header = ['Order ID', 'Submitted', 'Executed', 'Symbol', 'Name', 'Side', 'Quantity', 'Price (USD)', 'Total (USD)', 'Status', 'Reason'];
    const dateFormat = new Intl.DateTimeFormat('en-CA', {
      year: 'numeric', month: '2-digit', day: '2-digit',
      hour: '2-digit', minute: '2-digit', second: '2-digit', hour12: false,
    });
    const formatDate = (value: string | null) => (value ? dateFormat.format(new Date(value)).replace(',', '') : '');

    const lines = this.orders().map((order) => [
      order.orderLogId,
      formatDate(order.submittedAt),
      formatDate(order.executedAt),
      order.symbol,
      order.instrumentName,
      order.side,
      order.quantity,
      Number(order.price).toFixed(2),
      (order.quantity * Number(order.price)).toFixed(2),
      order.status,
      this.formatReason(order.reason),
    ]);

    const csv = [header, ...lines].map((row) => row.map((cell) => this.csvCell(cell)).join(',')).join('\r\n');
    // The BOM makes Excel read the file as UTF-8.
    const blob = new Blob(['\uFEFF', csv, '\r\n'], { type: 'text/csv;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `order-history-${new Date().toISOString().slice(0, 10)}.csv`;
    link.click();
    URL.revokeObjectURL(url);
  }

  private csvCell(value: string | number): string {
    let text = String(value);
    // Stop spreadsheet apps from running text that starts like a formula.
    if (typeof value === 'string' && /^[=+\-@\t\r]/.test(text)) {
      text = `'${text}`;
    }
    return /[",\r\n]/.test(text) ? `"${text.replaceAll('"', '""')}"` : text;
  }

  private fail(): void {
    this.errorMessage.set('Your order history could not be loaded. Please try again later.');
    this.isLoading.set(false);
  }
}
