import { CurrencyPipe, DatePipe, DecimalPipe, NgTemplateOutlet } from '@angular/common';
import { Component, OnInit, computed, effect, inject, signal, untracked } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { catchError, forkJoin, of, switchMap } from 'rxjs';
import { BarChart } from '../charts/bar-chart';
import { ChartBar, ChartSeries } from '../charts/chart-utils';
import { LineChart } from '../charts/line-chart';
import { formatCompactUsd, formatDay, formatFullDate, formatUsd } from '../format';
import { AuthService } from '../services/auth.service';
import { AdminCustomer, CommercialService } from '../services/commercial.service';
import { Holding, Instrument, OrderLogEntry } from '../services/holdings.service';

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

// US equity market: Monday-Friday, 9:30 AM to 4:00 PM Eastern. Exchange holidays are not modelled.
const MARKET_TIME_ZONE = 'America/New_York';
const MARKET_OPEN_MINUTES = 9 * 60 + 30;
const MARKET_CLOSE_MINUTES = 16 * 60;
const MARKET_HOURS = [9, 10, 11, 12, 13, 14, 15];
const marketClockFormat = new Intl.DateTimeFormat('en-US', {
  timeZone: MARKET_TIME_ZONE,
  weekday: 'short',
  hour: 'numeric',
  minute: 'numeric',
  hourCycle: 'h23',
});

const marketClock = (date: Date): { weekday: string; hour: number; minute: number } => {
  const parts = marketClockFormat.formatToParts(date);
  const read = (type: string): string => parts.find((p) => p.type === type)?.value ?? '';
  return { weekday: read('weekday'), hour: Number(read('hour')), minute: Number(read('minute')) };
};

const isMarketOpen = (date: Date): boolean => {
  const { weekday, hour, minute } = marketClock(date);
  if (weekday === 'Sat' || weekday === 'Sun') {
    return false;
  }
  const minutes = hour * 60 + minute;
  return minutes >= MARKET_OPEN_MINUTES && minutes < MARKET_CLOSE_MINUTES;
};

/** True when any part of the hour starting at `start` falls inside market hours. */
const touchesMarketHours = (start: Date): boolean =>
  isMarketOpen(start) || isMarketOpen(new Date(start.getTime() + 59 * 60_000));

const marketHourStart = (hour: number): string => (hour === 9 ? '9:30 AM' : hourLabel(hour));

interface StockQuote {
  price: number;
  change: number;
  changePercent: number;
}

const finite = (value: unknown): number | null => (typeof value === 'number' && Number.isFinite(value) ? value : null);

const parseQuotes = (body: unknown): Map<string, StockQuote> => {
  const quotes = new Map<string, StockQuote>();
  const root = body as { data?: { quotes?: unknown } } | null;
  const list = root?.data?.quotes;
  for (const item of Array.isArray(list) ? list : []) {
    const quote = (item as { quote?: Record<string, unknown> } | null)?.quote;
    const symbol = (item as { symbol?: unknown } | null)?.symbol;
    const price = finite(quote?.['price']);
    const change = finite(quote?.['change']);
    const changePercent = finite(quote?.['changePercent']);
    if (typeof symbol === 'string' && price !== null && change !== null && changePercent !== null) {
      quotes.set(symbol.toUpperCase(), { price, change, changePercent });
    }
  }
  return quotes;
};

const signedUsd = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', signDisplay: 'exceptZero' });
const signedPercent = new Intl.NumberFormat('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2, signDisplay: 'exceptZero' });

@Component({
  imports: [CurrencyPipe, DatePipe, DecimalPipe, NgTemplateOutlet, RouterLink, LineChart, BarChart],
  selector: 'app-commercial-page',
  styleUrl: './commercial-page.css',
  templateUrl: './commercial-page.html',
})
export class CommercialPage implements OnInit {
  private readonly api = inject(CommercialService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected mobileMenuOpen = false;
  protected readonly userDisplayName = this.auth.userProfile
    ? `${this.auth.userProfile.firstName} ${this.auth.userProfile.lastName}`
    : 'Account';

  readonly view = signal<'dashboard' | 'analytics'>('dashboard');
  readonly isLoading = signal(true);
  readonly errorMessage = signal('');

  private readonly customers = signal<AdminCustomer[]>([]);
  private readonly instruments = signal<Instrument[]>([]);
  private readonly allFilled = signal<OrderLogEntry[]>([]);

  protected readonly quotes = signal<ReadonlyMap<string, StockQuote>>(new Map());
  protected readonly selectedPortfolio = signal<{ clientId: number; name: string } | null>(null);
  protected readonly portfolioLoading = signal(false);
  protected readonly portfolioError = signal('');
  protected readonly portfolioSlices = signal<{ ticker: string; name: string; quantity: number; percentage: number; color: string }[]>([]);
  protected readonly portfolioTotalQuantity = computed(() =>
    this.portfolioSlices().reduce((sum, slice) => sum + slice.quantity, 0),
  );
  protected readonly portfolioChartBackground = computed(() => {
    const slices = this.portfolioSlices();
    if (!slices.length) {
      return 'conic-gradient(#edf1ec 0% 100%)';
    }
    let start = 0;
    const stops = slices.map((slice) => {
      const end = start + slice.percentage;
      const stop = `${slice.color} ${start}% ${end}%`;
      start = end;
      return stop;
    });
    return `conic-gradient(${stops.join(', ')})`;
  });
  private readonly portfolioColors = ['#287a52', '#d2a84a', '#547fb8', '#b96b55', '#8a70b5', '#55a4a0', '#ce7896', '#81934a'];
  private readonly requestedQuotes = new Set<string>();

  protected readonly formatUsd = formatUsd;
  protected readonly formatChange = (value: number): string => signedUsd.format(value);
  protected readonly formatChangePercent = (value: number): string => `${signedPercent.format(value)}%`;
  protected readonly formatCompactUsd = formatCompactUsd;
  protected readonly ranges = RANGES;
  protected readonly dashboardRanges = RANGES.filter((range) => !['day', 'week', '3m'].includes(range.id));
  protected readonly fullDate = formatFullDate;
  protected readonly hourTick = (date: Date): string => hourLabel(date.getHours());
  protected readonly hourTooltip = (date: Date): string => `${formatDay(date)}, ${hourLabel(date.getHours())}`;
  readonly range = signal<RangeId>('year');

  protected selectView(view: 'dashboard' | 'analytics'): void {
    this.range.set('year');
    this.view.set(view);
  }

  private readonly rangeDays = computed(() => RANGES.find((r) => r.id === this.range())!.days);
  protected readonly rangeLabel = computed(() => RANGES.find((r) => r.id === this.range())!.label.toLowerCase());
  protected readonly hourly = computed(() => this.rangeDays() === 1);

  /** Start of each chart bucket: hourly for a rolling day, daily otherwise. */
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

  private readonly tradesByMarketHour = computed(() => {
    const counts = new Map<number, number>(MARKET_HOURS.map((hour) => [hour, 0]));
    for (const o of this.filled()) {
      const submitted = new Date(o.submittedAt);
      if (isMarketOpen(submitted)) {
        const { hour } = marketClock(submitted);
        counts.set(hour, (counts.get(hour) ?? 0) + 1);
      }
    }
    return counts;
  });

  private readonly rollingTradesByMarketHour = computed(() => {
    const now = Date.now();
    const since = now - 24 * 3_600_000;
    const counts = new Map<number, number>(MARKET_HOURS.map((hour) => [hour, 0]));
    for (const o of this.allFilled()) {
      const submitted = new Date(o.submittedAt);
      const timestamp = submitted.getTime();
      if (timestamp >= since && timestamp <= now && isMarketOpen(submitted)) {
        const { hour } = marketClock(submitted);
        counts.set(hour, (counts.get(hour) ?? 0) + 1);
      }
    }
    return counts;
  });

  readonly peakHour = computed(() => {
    const counts = this.rollingTradesByMarketHour();
    let best: { hour: number; trades: number } | null = null;
    for (const hour of MARKET_HOURS) {
      const trades = counts.get(hour) ?? 0;
      if (trades > 0 && (!best || trades > best.trades)) {
        best = { hour, trades };
      }
    }
    return best && `${marketHourStart(best.hour)} – ${hourLabel(best.hour + 1)} ET`;
  });

  readonly hourBars = computed<ChartBar[]>(() =>
    MARKET_HOURS.map((hour) => ({
      label: marketHourStart(hour),
      detail: `${marketHourStart(hour)} – ${hourLabel(hour + 1)} ET`,
      value: this.tradesByMarketHour().get(hour) ?? 0,
    })),
  );

  readonly activeClients = computed(() => {
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const tomorrow = new Date(today);
    tomorrow.setDate(tomorrow.getDate() + 1);
    return new Set(
      this.allFilled()
        .filter((o) => {
          const submittedAt = new Date(o.submittedAt).getTime();
          return submittedAt >= today.getTime() && submittedAt < tomorrow.getTime();
        })
        .map((o) => o.userId),
    ).size;
  });

  private readonly clientVolumes = computed(() => {
    const volumes = new Map<number, number>();
    for (const o of this.filled()) {
      volumes.set(o.userId, (volumes.get(o.userId) ?? 0) + o.price * o.quantity);
    }
    const customers = new Map(this.customers().map((c) => [c.clientId, c]));
    return [...volumes.entries()]
      .filter(([clientId]) => {
        const customer = customers.get(clientId);
        const fullName = `${customer?.firstName ?? ''} ${customer?.lastName ?? ''}`.trim();
        return Boolean(fullName || customer?.email?.split('@')[0].trim());
      })
      .sort((a, b) => b[1] - a[1])
      .map(([clientId, volume]) => {
        const customer = customers.get(clientId);
        const fullName = `${customer?.firstName ?? ''} ${customer?.lastName ?? ''}`.trim();
        const emailName = customer?.email?.split('@')[0].replace(/[._-]+/g, ' ').trim();
        return { clientId, name: fullName || emailName || '', volume };
      });
  });

  readonly topClient = computed(() => this.clientVolumes()[0] ?? null);

  readonly topClients = computed(() => this.clientVolumes().slice(0, 5));

  readonly topStocks = computed(() => {
    const instruments = new Map(this.instruments().map((i) => [i.instrumentId, i]));
    const volumes = new Map<number, number>();
    for (const o of this.filled()) {
      volumes.set(o.instrumentId, (volumes.get(o.instrumentId) ?? 0) + o.price * o.quantity);
    }
    const top = [...volumes.entries()].sort((a, b) => b[1] - a[1]).slice(0, 10);
    const max = top[0]?.[1] ?? 1;
    return top.map(([instrumentId, volume]) => {
      const instrument = instruments.get(instrumentId);
      const symbol = instrument?.symbol ?? `#${instrumentId}`;
      return { instrumentId, symbol, name: instrument?.instrumentName || symbol, volume, share: (volume / max) * 100 };
    });
  });

  /** Chart buckets to plot: in the hourly (Day) view only hours that overlap market hours. */
  readonly chartDays = computed(() => (this.hourly() ? this.days().filter(touchesMarketHours) : this.days()));

  readonly volumeSeries = computed<ChartSeries[]>(() => {
    const totals = new Map<string, number>();
    for (const o of this.filled()) {
      const key = this.bucketKey(new Date(o.submittedAt));
      totals.set(key, (totals.get(key) ?? 0) + o.price * o.quantity);
    }
    return [{ name: 'Traded volume', color: 'var(--series-1)', values: this.chartDays().map((d) => totals.get(this.bucketKey(d)) ?? 0) }];
  });

  readonly signupBars = computed<ChartBar[]>(() => {
    const selectedRange = this.range();
    if (selectedRange === '6m' || selectedRange === 'year') {
      const monthCount = selectedRange === '6m' ? 6 : 12;
      const currentMonth = new Date();
      currentMonth.setDate(1);
      currentMonth.setHours(0, 0, 0, 0);
      const months = Array.from({ length: monthCount }, (_, index) => {
        const date = new Date(currentMonth.getFullYear(), currentMonth.getMonth() - (monthCount - 1 - index), 1);
        return { date, key: `${date.getFullYear()}-${date.getMonth()}` };
      });
      const monthKeys = new Set(months.map((month) => month.key));
      const counts = new Map<string, number>();
      for (const customer of this.customers()) {
        const created = new Date(customer.createdAt);
        const key = `${created.getFullYear()}-${created.getMonth()}`;
        if (monthKeys.has(key) && created <= new Date()) {
          counts.set(key, (counts.get(key) ?? 0) + 1);
        }
      }
      return months.map(({ date, key }) => ({
        label: date.toLocaleDateString('en-US', { month: 'short' }),
        detail: date.toLocaleDateString('en-US', { month: 'long', year: 'numeric' }),
        value: counts.get(key) ?? 0,
      }));
    }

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

  readonly newestCustomers = computed(() =>
    [...this.customers()].sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()),
  );

  protected readonly clientSearch = signal('');
  protected readonly clientMonth = signal('');
  protected readonly clientYear = signal('');
  protected readonly clientMonthOptions = Array.from({ length: 12 }, (_, index) => ({
    value: String(index + 1),
    label: new Date(2000, index, 1).toLocaleDateString('en-US', { month: 'long' }),
  }));
  protected readonly clientYearOptions = computed(() =>
    [...new Set(this.customers().map((customer) => new Date(customer.createdAt).getFullYear()).filter(Number.isFinite))]
      .sort((a, b) => b - a),
  );

  protected readonly filteredCustomers = computed(() => {
    const terms = this.clientSearch().toLowerCase().split(/\s+/).filter(Boolean);
    const selectedMonth = this.clientMonth();
    const selectedYear = this.clientYear();
    return this.newestCustomers().filter((c) => {
      const created = new Date(c.createdAt);
      if (selectedMonth && created.getMonth() + 1 !== Number(selectedMonth)) {
        return false;
      }
      if (selectedYear && created.getFullYear() !== Number(selectedYear)) {
        return false;
      }
      const haystack = `${c.firstName} ${c.lastName} ${c.email}`.toLowerCase();
      return terms.every((t) => haystack.includes(t));
    });
  });

  protected openClientPortfolio(client: { clientId: number; name: string }): void {
    this.selectedPortfolio.set(client);
    this.portfolioSlices.set([]);
    this.portfolioError.set('');
    this.portfolioLoading.set(true);
    this.api.getHoldings(client.clientId).subscribe({
      next: (holdings: Holding[]) => {
        if (this.selectedPortfolio()?.clientId !== client.clientId) {
          return;
        }
        const instruments = new Map(this.instruments().map((instrument) => [instrument.instrumentId, instrument]));
        const positions = holdings
          .filter((holding) => Number.isFinite(holding.quantity) && holding.quantity > 0)
          .map((holding) => {
            const instrument = instruments.get(holding.instrumentId);
            return {
              ticker: instrument?.symbol ?? `Asset ${holding.instrumentId}`,
              name: instrument?.instrumentName ?? instrument?.symbol ?? '',
              quantity: holding.quantity,
            };
          })
          .sort((a, b) => b.quantity - a.quantity);
        const total = positions.reduce((sum, position) => sum + position.quantity, 0);
        this.portfolioSlices.set(positions.map((position, index) => ({
          ...position,
          percentage: (position.quantity / total) * 100,
          color: this.portfolioColors[index % this.portfolioColors.length],
        })));
        this.portfolioLoading.set(false);
      },
      error: () => {
        if (this.selectedPortfolio()?.clientId !== client.clientId) {
          return;
        }
        this.portfolioError.set('This client’s portfolio could not be loaded.');
        this.portfolioLoading.set(false);
      },
    });
  }

  protected closeClientPortfolio(): void {
    this.selectedPortfolio.set(null);
    this.portfolioLoading.set(false);
  }

  constructor() {
    // Fetch quotes only for top-10 symbols that have not been requested yet, in one batch call.
    effect(() => {
      const symbols = this.topStocks().map((s) => s.symbol.toUpperCase()).filter((s) => !this.requestedQuotes.has(s));
      if (!symbols.length) {
        return;
      }
      symbols.forEach((s) => this.requestedQuotes.add(s));
      untracked(() =>
        this.api.getQuotes(symbols).subscribe({
          next: (body) => this.quotes.update((current) => new Map([...current, ...parseQuotes(body)])),
          error: () => symbols.forEach((s) => this.requestedQuotes.delete(s)),
        }),
      );
    });
  }

  ngOnInit(): void {
    this.api
      .refreshDatabase()
      .pipe(
        catchError(() => of(null)),
        switchMap(() =>
          forkJoin({
            customers: this.api.getAllCustomers(),
            logs: this.api.getAllLogs(),
            instruments: this.api.getInstruments(),
          }),
        ),
      )
      .subscribe({
      next: ({ customers, logs, instruments }) => {
        this.customers.set(customers.filter((c) => !c.role || c.role === 'CUSTOMER'));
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
