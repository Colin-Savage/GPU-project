import { CurrencyPipe, DatePipe, DecimalPipe } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AccountChip } from '../account-chip/account-chip';
import { WorkspaceNav } from '../workspace-nav/workspace-nav';
import { AuthService } from '../services/auth.service';
import { CustomerIdentity, Holding, HoldingsService, Instrument, OrderLogEntry } from '../services/holdings.service';
import { forkJoin, switchMap, tap } from 'rxjs';

interface RecentOrder extends OrderLogEntry {
  symbol: string;
}

interface HoldingSlice {
  instrumentId: number;
  ticker: string;
  quantity: number;
  percentage: number;
  color: string;
}

@Component({
  imports: [RouterLink, AccountChip, WorkspaceNav, DecimalPipe, CurrencyPipe, DatePipe],
  selector: 'app-dashboard',
  styleUrl: './dashboard.css',
  templateUrl: './dashboard.html',
})
export class Dashboard implements OnInit {
  private readonly chartColors = ['#287a52', '#d2a84a', '#547fb8', '#b96b55', '#8a70b5', '#55a4a0', '#ce7896', '#81934a'];

  readonly currentDate = new Intl.DateTimeFormat('en-US', {
    weekday: 'long',
    month: 'long',
    day: 'numeric',
    year: 'numeric',
  }).format(new Date()).toUpperCase();

  holdingBreakdown: HoldingSlice[] = [];
  chartBackground = 'conic-gradient(#edf1ec 0% 100%)';
  totalQuantity = 0;
  cash = 0;
  recentOrders: RecentOrder[] = [];
  isLoading = true;
  errorMessage = '';

  constructor(
    private readonly auth: AuthService,
    private readonly holdingsService: HoldingsService,
    private readonly cdr: ChangeDetectorRef,
  ) {}

  ngOnInit(): void {
    const email = this.auth.userEmail;
    if (!email) {
      this.failToLoad();
      return;
    }

    this.holdingsService.getCustomerByEmail(email).pipe(
      tap((customer: CustomerIdentity) => {
        this.cash = Number(customer.cash) || 0;
        this.cdr.markForCheck();
      }),
      switchMap((customer: CustomerIdentity) => forkJoin({
        holdings: this.holdingsService.getHoldings(customer.clientId),
        instruments: this.holdingsService.getInstruments(),
        orders: this.holdingsService.getOrderHistory(customer.clientId),
      })),
    ).subscribe({
      next: ({ holdings, instruments, orders }) => {
        this.setBreakdown(holdings, instruments);
        this.setRecentOrders(orders, instruments);
        this.isLoading = false;
        this.cdr.markForCheck();
      },
      error: () => this.failToLoad(),
    });
  }

  private setRecentOrders(orders: OrderLogEntry[], instruments: Instrument[]): void {
    const symbols = new Map(instruments.map((instrument) => [instrument.instrumentId, instrument.symbol]));
    this.recentOrders = [...orders]
      .sort((a, b) => new Date(b.submittedAt).getTime() - new Date(a.submittedAt).getTime())
      .slice(0, 7)
      .map((order) => ({ ...order, symbol: symbols.get(order.instrumentId) ?? `Instrument ${order.instrumentId}` }));
  }

  private setBreakdown(holdings: Holding[], instruments: Instrument[]): void {
    const instrumentsById = new Map(instruments.map((instrument) => [instrument.instrumentId, instrument]));
    const quantitiesByInstrument = new Map<number, number>();
    for (const holding of holdings) {
      if (Number.isFinite(holding.quantity) && holding.quantity > 0) {
        quantitiesByInstrument.set(
          holding.instrumentId,
          (quantitiesByInstrument.get(holding.instrumentId) ?? 0) + holding.quantity,
        );
      }
    }

    this.totalQuantity = [...quantitiesByInstrument.values()].reduce((total, quantity) => total + quantity, 0);
    this.holdingBreakdown = [...quantitiesByInstrument.entries()]
      .sort(([, quantityA], [, quantityB]) => quantityB - quantityA)
      .map(([instrumentId, quantity], index) => ({
        instrumentId,
        ticker: instrumentsById.get(instrumentId)?.symbol || `Instrument ${instrumentId}`,
        quantity,
        percentage: (quantity / this.totalQuantity) * 100,
        color: this.chartColors[index % this.chartColors.length],
      }));

    let position = 0;
    const segments = this.holdingBreakdown.map((slice) => {
      const start = position;
      position += slice.percentage;
      return `${slice.color} ${start.toFixed(2)}% ${position.toFixed(2)}%`;
    });
    this.chartBackground = segments.length
      ? `conic-gradient(${segments.join(', ')})`
      : 'conic-gradient(#edf1ec 0% 100%)';
  }

  private failToLoad(): void {
    this.errorMessage = 'Your holdings could not be loaded. Please try again later.';
    this.isLoading = false;
    this.cdr.markForCheck();
  }
}
