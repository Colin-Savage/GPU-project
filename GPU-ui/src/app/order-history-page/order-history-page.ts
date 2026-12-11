import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { forkJoin, switchMap } from 'rxjs';
import { AccountChip } from '../account-chip/account-chip';
import { AuthService } from '../services/auth.service';
import { HoldingsService, OrderLogEntry } from '../services/holdings.service';
import { MarketStatusService } from '../services/market-status.service';
import { WorkspaceNav } from '../workspace-nav/workspace-nav';
import { StaffSidebar } from '../staff-sidebar/staff-sidebar';

interface OrderRow extends OrderLogEntry {
  symbol: string;
  instrumentName: string;
}

@Component({
  imports: [RouterLink, AccountChip, WorkspaceNav, StaffSidebar, DatePipe, CurrencyPipe],
  selector: 'app-order-history-page',
  styleUrl: './order-history-page.css',
  templateUrl: './order-history-page.html',
})
export class OrderHistoryPage implements OnInit {
  readonly currentDate = new Intl.DateTimeFormat('en-US', {
    weekday: 'long', month: 'long', day: 'numeric', year: 'numeric',
  }).format(new Date()).toUpperCase();
  private readonly auth = inject(AuthService);
  private readonly holdingsService = inject(HoldingsService);
  private readonly route = inject(ActivatedRoute);
  readonly marketIsOpen = inject(MarketStatusService).isOpen;

  readonly orders = signal<OrderRow[]>([]);
  readonly isLoading = signal(true);
  readonly errorMessage = signal('');
  readonly supportAccountName = signal('');
  readonly isSupportView = signal(false);
  readonly accountViewRole = signal<'Support' | 'Compliance'>('Support');
  supportQueryParams: Record<string, string | number> | null = null;

  get isCustomer(): boolean {
    return this.auth.userRole === 'CUSTOMER';
  }

  get isStaffUser(): boolean {
    return this.auth.userRole === 'SUPPORT' || this.auth.userRole === 'COMPLIANCE';
  }

  get brandHomePath(): string {
    return this.auth.userRole === 'SUPPORT' ? '/support' : this.auth.userRole === 'COMPLIANCE' ? '/compliance' : '/dashboard';
  }

  ngOnInit(): void {
    const query = this.route.snapshot.queryParamMap;
    const supportUserId = Number(query.get('supportUserId'));
    const supportFirstName = query.get('supportFirstName')?.trim() ?? '';
    const supportLastName = query.get('supportLastName')?.trim() ?? '';
    if ((this.auth.userRole === 'SUPPORT' || this.auth.userRole === 'COMPLIANCE') && Number.isInteger(supportUserId) && supportUserId > 0) {
      this.isSupportView.set(true);
      this.accountViewRole.set(this.auth.userRole === 'COMPLIANCE' ? 'Compliance' : 'Support');
      this.supportAccountName.set(`${supportFirstName} ${supportLastName}`.trim() || 'Customer');
      this.supportQueryParams = { supportUserId, supportFirstName, supportLastName };
      this.loadHistory(supportUserId);
      return;
    }

    const email = this.auth.userEmail;
    if (!email) {
      this.fail();
      return;
    }

    this.holdingsService.getCustomerByEmail(email).pipe(
      switchMap((customer) => this.getHistoryData(customer.clientId)),
    ).subscribe({
      next: (data) => this.setHistory(data),
      error: () => this.fail(),
    });
  }

  private loadHistory(userId: number): void {
    this.getHistoryData(userId).subscribe({
      next: (data) => this.setHistory(data),
      error: () => this.fail(),
    });
  }

  private getHistoryData(userId: number) {
    return forkJoin({
      history: this.holdingsService.getOrderHistory(userId),
      instruments: this.holdingsService.getInstruments(),
    });
  }

  private setHistory({ history, instruments }: { history: OrderLogEntry[]; instruments: { instrumentId: number; symbol: string; instrumentName?: string }[] }): void {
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
    const profile = this.auth.userProfile;
    const [firstName, lastName] = this.isSupportView()
      ? [this.route.snapshot.queryParamMap.get('supportFirstName')?.trim(), this.route.snapshot.queryParamMap.get('supportLastName')?.trim()]
      : [profile?.firstName, profile?.lastName];
    const today = new Date().toISOString().slice(0, 10);
    link.download = `history-${lastName || 'Customer'}-${firstName || 'Account'}-${today}.csv`;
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
