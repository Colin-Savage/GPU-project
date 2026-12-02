import { CurrencyPipe, NgTemplateOutlet } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { BarChart } from '../charts/bar-chart';
import { ChartBar, ChartSeries } from '../charts/chart-utils';
import { LineChart } from '../charts/line-chart';
import { formatCompactUsd, formatDay, formatFullDate, formatUsd } from '../format';
import { AuthService } from '../services/auth.service';
import { AdminCustomer, CommercialService } from '../services/commercial.service';
import { Instrument, OrderLogEntry } from '../services/holdings.service';

const RANGES = [
  { id: 'day', label: 'Day', days: 1 },
  { id: 'week', label: 'Week', days: 7 },
  { id: 'month', label: 'Month', days: 30 },
  { id: '3m', label: '3 months', days: 90 },
  { id: '6m', label: '6 months', days: 180 },
  { id: 'year', label: 'Year', days: 365 },
] as const;

type RangeId = (typeof RANGES)[number]['id'];

const dayKey = (date: Date): string => `${date.getFullYear()}-${date.getMonth()}-${date.getDate()}`;

const hourLabel = (hour: number): string => {
  const suffix = hour < 12 ? 'AM' : 'PM';
  return `${hour % 12 || 12} ${suffix}`;
};

@Component({
  imports: [CurrencyPipe, NgTemplateOutlet, RouterLink, LineChart, BarChart],
  selector: 'app-commercial-page',
  styleUrl: './commercial-page.css',
  templateUrl: './commercial-page.html',
})
export class CommercialPage implements OnInit {
  private readonly api = inject(CommercialService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly view = signal<'dashboard' | 'analytics'>('dashboard');
  readonly isLoading = signal(true);
  readonly errorMessage = signal('');

  private readonly customers = signal<AdminCustomer[]>([]);
  private readonly instruments = signal<Instrument[]>([]);
  private readonly allFilled = signal<OrderLogEntry[]>([]);

  protected readonly formatUsd = formatUsd;
  protected readonly formatCompactUsd = formatCompactUsd;
  protected readonly ranges = RANGES;
  protected readonly fullDate = formatFullDate;
  protected readonly hourTick = (date: Date): string => hourLabel(date.getHours());
  protected readonly hourTooltip = (date: Date): string => `${formatDay(date)}, ${hourLabel(date.getHours())}`;
  readonly range = signal<RangeId>('week');

  private readonly rangeDays = computed(() => RANGES.find((r) => r.id === this.range())!.days);
  protected readonly rangeLabel = computed(() => RANGES.find((r) => r.id === this.range())!.label.toLowerCase());
  protected readonly hourly = computed(() => this.rangeDays() === 1);

  /** Start of each chart bucket: hourly for a day, daily otherwise. */
  readonly days = computed(() => {
    const now = new Date();
    if (this.hourly()) {
      now.setMinutes(0, 0, 0);
      return Array.from({ length: 24 }, (_, i) => new Date(now.getTime() - (23 - i) * 3_600_000));
    }
    now.setHours(0, 0, 0, 0);
    const count = this.rangeDays();
    return Array.from({ length: count }, (_, i) => {
      const date = new Date(now);
      date.setDate(now.getDate() - (count - 1 - i));
      return date;
    });
  });

  private readonly bucketKey = (date: Date): string => (this.hourly() ? `${dayKey(date)}-${date.getHours()}` : dayKey(date));

  private readonly filled = computed(() => {
    const since = this.days()[0].getTime();
    return this.allFilled().filter((o) => new Date(o.submittedAt).getTime() >= since);
  });

  readonly totalVolume = computed(() => this.filled().reduce((sum, o) => sum + o.price * o.quantity, 0));
  readonly totalTrades = computed(() => this.filled().length);
  readonly totalShares = computed(() => this.filled().reduce((sum, o) => sum + o.quantity, 0));

  private readonly tradesByHour = computed(() => {
    const counts = Array.from({ length: 24 }, () => 0);
    for (const o of this.filled()) {
      counts[new Date(o.submittedAt).getHours()]++;
    }
    return counts;
  });

  readonly peakHour = computed(() => {
    const counts = this.tradesByHour();
    const max = Math.max(...counts);
    if (max === 0) {
      return null;
    }
    const hour = counts.indexOf(max);
    return { range: `${hourLabel(hour)} – ${hourLabel((hour + 1) % 24)}`, trades: max };
  });

  readonly hourBars = computed<ChartBar[]>(() =>
    this.tradesByHour().map((value, hour) => ({
      label: hourLabel(hour),
      detail: `${hourLabel(hour)} – ${hourLabel((hour + 1) % 24)}`,
      value,
    })),
  );

  readonly activeClients = computed(() => new Set(this.filled().map((o) => o.userId)).size);

  readonly topClient = computed(() => {
    const volumes = new Map<number, number>();
    for (const o of this.filled()) {
      volumes.set(o.userId, (volumes.get(o.userId) ?? 0) + o.price * o.quantity);
    }
    const best = [...volumes.entries()].sort((a, b) => b[1] - a[1])[0];
    if (!best) {
      return null;
    }
    const customer = this.customers().find((c) => c.clientId === best[0]);
    return { name: customer ? `${customer.firstName} ${customer.lastName}` : `Client ${best[0]}`, volume: best[1] };
  });

  readonly topStocks = computed(() => {
    const symbols = new Map(this.instruments().map((i) => [i.instrumentId, i.symbol]));
    const volumes = new Map<string, number>();
    for (const o of this.filled()) {
      const symbol = symbols.get(o.instrumentId) ?? `#${o.instrumentId}`;
      volumes.set(symbol, (volumes.get(symbol) ?? 0) + o.price * o.quantity);
    }
    const top = [...volumes.entries()].sort((a, b) => b[1] - a[1]).slice(0, 10);
    const max = top[0]?.[1] ?? 1;
    return top.map(([symbol, volume]) => ({ symbol, volume, share: (volume / max) * 100 }));
  });

  readonly volumeSeries = computed<ChartSeries[]>(() => {
    const totals = new Map<string, number>();
    for (const o of this.filled()) {
      const key = this.bucketKey(new Date(o.submittedAt));
      totals.set(key, (totals.get(key) ?? 0) + o.price * o.quantity);
    }
    return [{ name: 'Traded volume', color: 'var(--series-1)', values: this.days().map((d) => totals.get(this.bucketKey(d)) ?? 0) }];
  });

  readonly signupBars = computed<ChartBar[]>(() => {
    const counts = new Map<string, number>();
    for (const c of this.customers()) {
      const key = this.bucketKey(new Date(c.createdAt));
      counts.set(key, (counts.get(key) ?? 0) + 1);
    }
    return this.days().map((d) => ({
      label: this.hourly() ? hourLabel(d.getHours()) : formatDay(d),
      detail: this.hourly() ? `${formatDay(d)}, ${hourLabel(d.getHours())}` : d.toLocaleDateString('en-US', { weekday: 'short', month: 'short', day: 'numeric' }),
      value: counts.get(this.bucketKey(d)) ?? 0,
    }));
  });

  ngOnInit(): void {
    forkJoin({
      customers: this.api.getAllCustomers(),
      logs: this.api.getAllLogs(),
      instruments: this.api.getInstruments(),
    }).subscribe({
      next: ({ customers, logs, instruments }) => {
        this.customers.set(customers);
        this.instruments.set(instruments);
        this.allFilled.set(logs.filter((o) => o.status === 'FILLED'));
        this.isLoading.set(false);
      },
      error: () => {
        this.errorMessage.set('Analytics could not be loaded. Please try again later.');
        this.isLoading.set(false);
      },
    });
  }

  logout(): void {
    this.auth.logout();
    void this.router.navigateByUrl('/login');
  }
}

