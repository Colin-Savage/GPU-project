import { CurrencyPipe, DecimalPipe, PercentPipe } from '@angular/common';
import { ChangeDetectorRef, Component, DestroyRef, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AccountChip } from '../account-chip/account-chip';
import { WorkspaceNav } from '../workspace-nav/workspace-nav';
import { StaffSidebar } from '../staff-sidebar/staff-sidebar';
import { AuthService } from '../services/auth.service';
import { DevCashService } from '../services/dev-cash.service';
import { MarketStatusService } from '../services/market-status.service';
import { CustomerIdentity, Holding, HoldingsService, Instrument } from '../services/holdings.service';
import { catchError, forkJoin, map, Observable, of, switchMap, tap, timeout } from 'rxjs';

interface HoldingSlice {
  instrumentId: number;
  ticker: string;
  name: string;
  assetClass: string;
  currency: string;
  quantity: number;
  price: number | null;
  dailyChange: number | null;
  dailyChangePercent: number | null;
  value: number | null;
  chartValue: number | null;
  displayCurrency: string;
  displayPrice: number | null;
  displayDailyChange: number | null;
  displayValue: number | null;
  percentage: number;
  color: string;
}

interface QuoteDetails {
  price: number;
  change: number | null;
  changePercent: number | null;
}

interface LoadedPrices {
  quotes: Record<number, QuoteDetails | null>;
  usdInrRate: number | null;
}

const MAX_SLICES = 7;
const OTHER_COLOR = '#aab4ac';
const isIndianMarketSymbol = (symbol: string): boolean => /\.(NS|BO)$/i.test(symbol);

@Component({
  imports: [FormsModule, RouterLink, AccountChip, WorkspaceNav, StaffSidebar, DecimalPipe, CurrencyPipe, PercentPipe],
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
  totalValue = 0;
  portfolioDailyChange: number | null = null;
  portfolioDailyChangePercent: number | null = null;
  portfolioChangeCurrency: string | null = null;
  valueBased = false;
  cash = 0;
  holdings: HoldingSlice[] = [];
  instruments: Instrument[] = [];
  instrumentSearchTerm = '';
  marketFilter = 'ALL';
  resultsLimit = '10';
  searchPerformed = false;
  currentTip = "";
  instrumentsError = '';
  selectedInstrument: Instrument | null = null;
  selectedInstrumentQuote: number | null = null;
  selectedInstrumentDailyChange: { change: number | null; changePercent: number | null } | null = null;
  isLoadingInstrumentQuote = false;
  instrumentQuoteError = '';
  private instrumentQuoteRequestId = 0;
  isLoading = true;
  errorMessage = '';
  readonly markets = [
    { value: 'ALL', label: 'All markets' },
    { value: 'EQUITY_US', label: 'United States' },
    { value: 'EQUITY_IN', label: 'India' },
    { value: 'FX', label: 'Foreign Exchange' },
    { value: 'CRYPTO', label: 'Crypto' },
  ];
  readonly limits = [
    { value: '5', label: 'Show 5' },
    { value: '10', label: 'Show 10' },
    { value: '15', label: 'Show 15' },
    { value: '20', label: 'Show 20' },
    { value: 'ALL', label: 'Show all' },
  ];

  private readonly destroyRef = inject(DestroyRef);
  readonly marketIsOpen = inject(MarketStatusService).isOpen;

  private readonly route = inject(ActivatedRoute);
  isSupportView = false;
  readonly isCustomer: boolean;
  supportAccountName = '';
  private supportUserId: number | null = null;
  supportQueryParams: Record<string, string | number> | null = null;

  get brandHomePath(): string {
    return this.auth.userRole === 'SUPPORT' ? '/support' : this.auth.userRole === 'COMPLIANCE' ? '/compliance' : '/dashboard';
  }

  get isStaffUser(): boolean {
    return this.auth.userRole === 'SUPPORT' || this.auth.userRole === 'COMPLIANCE';
  }

  constructor(
    private readonly auth: AuthService,
    private readonly holdingsService: HoldingsService,
    private readonly router: Router,
    private readonly cdr: ChangeDetectorRef,
    protected readonly devCash: DevCashService,
  ) {
    this.isCustomer = auth.userRole === 'CUSTOMER';
  }

  ngOnInit(): void {
    this.holdingsService.getInstruments().subscribe({
      next: (instruments) => {
        this.instruments = instruments;
        this.cdr.markForCheck();
      },
      error: () => {
        this.instrumentsError = 'Instruments could not be loaded. Please try again later.';
        this.cdr.markForCheck();
      },
    });
    const params = this.route.snapshot.queryParamMap;
    const supportUserId = Number(params.get('supportUserId'));
    if (this.isStaffUser && Number.isInteger(supportUserId) && supportUserId > 0) {
      this.isSupportView = true;
      this.supportUserId = supportUserId;
      this.supportAccountName = `${params.get('supportFirstName') ?? ''} ${params.get('supportLastName') ?? ''}`.trim() || 'Customer';
      this.supportQueryParams = {
        supportUserId,
        supportFirstName: params.get('supportFirstName') ?? '',
        supportLastName: params.get('supportLastName') ?? '',
      };
    }

    const email = this.auth.userEmail;
    if (!this.isSupportView && !email) {
      this.failToLoad();
      return;
    }

    // Only the balance changes, so skip reloading holdings and quotes.
    const getCustomer = () => this.isSupportView && this.supportUserId !== null
      ? this.holdingsService.getCustomerById(this.supportUserId)
      : this.holdingsService.getCustomerByEmail(email!);

    if (!this.isSupportView) {
      this.devCash.cashAdded$.pipe(
        switchMap(() => getCustomer()),
        takeUntilDestroyed(this.destroyRef),
      ).subscribe((customer) => {
        this.cash = Number(customer.cash) || 0;
        this.cdr.markForCheck();
      });
    }

    getCustomer().pipe(
      tap((customer: CustomerIdentity) => {
        this.cash = Number(customer.cash) || 0;
        this.cdr.markForCheck();
      }),
      switchMap((customer: CustomerIdentity) => forkJoin({
        holdings: this.holdingsService.getHoldings(customer.clientId),
        instruments: this.holdingsService.getInstruments(),
      })),
      switchMap((data) => this.loadPrices(data.holdings, data.instruments).pipe(
        map((loadedPrices) => ({ ...data, ...loadedPrices })),
      )),
    ).subscribe({
      next: ({ holdings, instruments, quotes, usdInrRate }) => {
        this.setBreakdown(holdings, instruments, quotes, usdInrRate);
        this.isLoading = false;
        this.cdr.markForCheck();
      },
      error: () => this.failToLoad(),
    });
  }

  get searchResults(): Instrument[] {
    const query = this.instrumentSearchTerm.trim().toLowerCase();
    const matches = this.instruments
      .filter((instrument) => this.marketFilter === 'ALL' || instrument.assetClass === this.marketFilter)
      .filter((instrument) => !query || instrument.symbol.toLowerCase().includes(query) ||
        (instrument.instrumentName ?? '').toLowerCase().includes(query) ||
        instrument.assetClass.toLowerCase().includes(query));
    return this.resultsLimit === 'ALL' ? matches : matches.slice(0, Number(this.resultsLimit));
  }

  searchStocks(): void {
    this.instrumentQuoteRequestId++;
    this.selectedInstrument = null;
    this.selectedInstrumentQuote = null;
    this.selectedInstrumentDailyChange = null;
    this.isLoadingInstrumentQuote = false;
    this.instrumentQuoteError = '';
    this.searchPerformed = true;
  }

  getATip(): void{
    const gamblers = `<s>${"gamblers"}</s>`;
    const tipList = ["99% of " + gamblers + " investors quit before they hit it big!",
      "If you hold both long and short positions, you can't lose!",
      "HONK!",
      "We support tax evasion!",
      "The Golden Goose has not paid its taxes since 2004.",
      "If you haven't caused a recession, you haven't tried hard enough.",
      "Having an eggsistential crisis? Try the [+Money] button!",
      "If you run out of money, just print more.",
      "Stop losses are for the weak. Let it go to zero. Make them liquidate you.",
      ""]; 
      this.currentTip = tipList[Math.floor(Math.random() * tipList.length)]; 
  }

  selectInstrument(instrument: Instrument): void {
    const requestId = ++this.instrumentQuoteRequestId;
    this.selectedInstrument = instrument;
    this.selectedInstrumentQuote = null;
    this.selectedInstrumentDailyChange = null;
    this.instrumentQuoteError = '';
    this.isLoadingInstrumentQuote = true;
    this.holdingsService.getQuote(instrument.symbol).pipe(timeout({ first: 15000 })).subscribe({
      next: (body) => {
        if (requestId !== this.instrumentQuoteRequestId || this.selectedInstrument?.instrumentId !== instrument.instrumentId) return;
        const quote = this.extractQuote(body);
        const price = quote?.price ?? null;
        if (price === null) {
          this.finishInstrumentQuote(requestId, instrument, null, 'Live price is unavailable.');
          return;
        }
        if (!isIndianMarketSymbol(instrument.symbol)) {
          this.finishInstrumentQuote(requestId, instrument, price, '', quote);
          return;
        }

        this.holdingsService.getQuote('FX:USDINR').pipe(timeout({ first: 15000 })).subscribe({
          next: (fxBody) => {
            const usdInrRate = this.extractPrice(fxBody);
            const usdPrice = usdInrRate !== null && usdInrRate > 0 ? price / usdInrRate : null;
            this.finishInstrumentQuote(
              requestId,
              instrument,
              usdPrice,
              usdPrice === null ? 'Could not convert the Indian-market quote to USD.' : '',
              quote ? {
                ...quote,
                change: quote.change !== null && usdInrRate !== null && usdInrRate > 0 ? quote.change / usdInrRate : null,
              } : null,
            );
          },
          error: () => this.finishInstrumentQuote(requestId, instrument, null, 'Could not load the USD/INR conversion rate.'),
        });
      },
      error: () => {
        this.finishInstrumentQuote(requestId, instrument, null, 'Could not load a live price.');
      },
    });
  }

  private finishInstrumentQuote(
    requestId: number,
    instrument: Instrument,
    price: number | null,
    error = '',
    quote: QuoteDetails | null = null,
  ): void {
    if (requestId !== this.instrumentQuoteRequestId || this.selectedInstrument?.instrumentId !== instrument.instrumentId) return;
    this.selectedInstrumentQuote = price;
    this.selectedInstrumentDailyChange = quote ? { change: quote.change, changePercent: quote.changePercent } : null;
    this.instrumentQuoteError = error;
    this.isLoadingInstrumentQuote = false;
    this.cdr.markForCheck();
  }

  formatSelectedInstrumentChange(): string | null {
    const change = this.selectedInstrumentDailyChange;
    if (!change) return null;
    const dollar = change.change === null
      ? null
      : `$${change.change >= 0 ? '+' : '-'}${Math.abs(change.change).toFixed(2)}`;
    const percent = change.changePercent === null
      ? null
      : `(${change.changePercent >= 0 ? '+' : '-'}${Math.abs(change.changePercent).toFixed(2)}%)`;
    const display = [dollar, percent].filter((value): value is string => value !== null).join(' ');
    return display || null;
  }

  openInstrument(instrument: Instrument): void {
    if (this.selectedInstrument?.instrumentId !== instrument.instrumentId || this.selectedInstrumentQuote === null) return;
    void this.router.navigate(['/trade'], {
      queryParams: { ...this.supportQueryParams, symbol: instrument.symbol, quote: this.selectedInstrumentQuote },
    });
  }

  private loadPrices(holdings: Holding[], instruments: Instrument[]): Observable<LoadedPrices> {
    const symbolsById = new Map(instruments.map((instrument) => [instrument.instrumentId, instrument.symbol]));
    const heldIds = [...new Set(holdings.filter((holding) => holding.quantity > 0).map((holding) => holding.instrumentId))]
      .filter((id) => symbolsById.has(id));
    if (!heldIds.length) {
      return of({ quotes: {}, usdInrRate: null });
    }

    const hasIndianHoldings = heldIds.some((id) => isIndianMarketSymbol(symbolsById.get(id)!));
    // Include USD/INR in the batch only when charting Indian symbols, alongside all held instruments.
    const symbols = heldIds.map((id) => symbolsById.get(id)!);
    const requestedSymbols = hasIndianHoldings ? [...symbols, 'FX:USDINR'] : symbols;
    return this.holdingsService.getQuotes(requestedSymbols).pipe(
      map((body) => this.extractPrices(body)),
      catchError(() => of(new Map<string, QuoteDetails>())),
      map((pricesBySymbol) => ({
        quotes: Object.fromEntries(
          heldIds.map((id) => [id, pricesBySymbol.get(symbolsById.get(id)!.toUpperCase()) ?? null]),
        ) as Record<number, QuoteDetails | null>,
        usdInrRate: hasIndianHoldings ? pricesBySymbol.get('FX:USDINR')?.price ?? null : null,
      })),
    );
  }

  private extractPrices(body: unknown): Map<string, QuoteDetails> {
    const prices = new Map<string, QuoteDetails>();
    const root = body as Record<string, unknown> | null;
    const data = (root?.['data'] ?? root) as Record<string, unknown> | unknown[] | null;
    const list = Array.isArray(data) ? data : (data as Record<string, unknown> | null)?.['quotes'] ?? data;

    if (Array.isArray(list)) {
      for (const item of list as Record<string, unknown>[]) {
        const symbol = item?.['symbol'] ?? item?.['ticker'] ?? item?.['s'];
        const quote = this.extractQuote(item);
        if (typeof symbol === 'string' && quote !== null) {
          prices.set(symbol.toUpperCase(), quote);
        }
      }
    } else if (list && typeof list === 'object') {
      for (const [symbol, value] of Object.entries(list as Record<string, unknown>)) {
        const quote = typeof value === 'number'
          ? { price: value, change: null, changePercent: null }
          : this.extractQuote(value as Record<string, unknown>);
        if (quote !== null && quote.price > 0) {
          prices.set(symbol.toUpperCase(), quote);
        }
      }
    }
    return prices;
  }

  private extractQuote(body: Record<string, unknown>): QuoteDetails | null {
    const price = this.extractPrice(body);
    if (price === null) return null;
    return {
      price,
      change: this.findQuoteNumber(body, ['change', 'changeAmount', 'd']),
      changePercent: this.findQuoteNumber(body, ['changePercent', 'change_percentage', 'dp']),
    };
  }

  private findQuoteNumber(body: unknown, keys: string[], depth = 0): number | null {
    if (!body || typeof body !== 'object' || depth > 6) return null;
    if (Array.isArray(body)) {
      for (const item of body) {
        const found = this.findQuoteNumber(item, keys, depth + 1);
        if (found !== null) return found;
      }
      return null;
    }
    const source = body as Record<string, unknown>;
    for (const key of keys) {
      const value = Number(source[key]);
      if (source[key] != null && Number.isFinite(value)) return value;
    }
    for (const value of Object.values(source)) {
      if (value && typeof value === 'object') {
        const found = this.findQuoteNumber(value, keys, depth + 1);
        if (found !== null) return found;
      }
    }
    return null;
  }

  private extractPrice(body: Record<string, unknown>): number | null {
    const priceKeys = ['price', 'lastPrice', 'last', 'currentPrice', 'regularMarketPrice', 'c'];
    const search = (value: unknown, depth: number): number | null => {
      if (!value || typeof value !== 'object' || depth > 4) return null;
      const source = value as Record<string, unknown>;
      for (const key of priceKeys) {
        const price = Number(source[key]);
        if (source[key] != null && Number.isFinite(price) && price > 0) return price;
      }
      for (const key of ['quote', 'data', 'result', 'response']) {
        const nestedPrice = search(source[key], depth + 1);
        if (nestedPrice !== null) return nestedPrice;
      }
      return null;
    };
    return search(body, 0);
  }

  private setBreakdown(holdings: Holding[], instruments: Instrument[], prices: Record<number, QuoteDetails | null>, usdInrRate: number | null): void {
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

    // Indian .NS prices are quoted in INR; convert them to USD for chart valuation using the inverse USD/INR quote.
    const entries = [...quantitiesByInstrument.entries()].map(([instrumentId, quantity]) => ({
      instrumentId,
      quantity,
      value: prices[instrumentId] != null ? quantity * prices[instrumentId]!.price : null,
      chartValue: prices[instrumentId] == null
        ? null
        : isIndianMarketSymbol(instrumentsById.get(instrumentId)?.symbol ?? '')
          ? usdInrRate !== null && Number.isFinite(usdInrRate) && usdInrRate > 0
            ? quantity * prices[instrumentId]!.price / usdInrRate
            : null
          : quantity * prices[instrumentId]!.price,
    }));
    this.valueBased = entries.length > 0 && entries.every((entry) => entry.chartValue !== null && Number.isFinite(entry.chartValue));
    const weight = (entry: { quantity: number; chartValue: number | null }) => (this.valueBased ? entry.chartValue! : entry.quantity);
    entries.sort((a, b) => weight(b) - weight(a));

    this.totalQuantity = entries.reduce((total, entry) => total + entry.quantity, 0);
    this.totalValue = this.valueBased ? entries.reduce((total, entry) => total + entry.chartValue!, 0) : 0;
    const totalWeight = entries.reduce((total, entry) => total + weight(entry), 0);

    const dailyChanges = entries
      .map((entry) => prices[entry.instrumentId]?.change)
      .filter((change): change is number => change !== null && change !== undefined && Number.isFinite(change));
    const dailyChangePercents = entries
      .map((entry) => prices[entry.instrumentId]?.changePercent)
      .filter((change): change is number => change !== null && change !== undefined && Number.isFinite(change));
    const currencies = new Set(entries.map((entry) => instrumentsById.get(entry.instrumentId)?.currency).filter(Boolean));
    this.portfolioChangeCurrency = currencies.size === 1 ? [...currencies][0]! : 'USD';
    this.portfolioDailyChange = dailyChanges.length
      ? dailyChanges.reduce((total, change) => total + change, 0)
      : null;
    this.portfolioDailyChangePercent = dailyChangePercents.length
      ? dailyChangePercents.reduce((total, change) => total + change, 0)
      : null;

    const toSlice = (entry: (typeof entries)[number], index: number): HoldingSlice => {
      const instrument = instrumentsById.get(entry.instrumentId);
      const isIndianStock = isIndianMarketSymbol(instrument?.symbol ?? '');
      const displayCurrency = isIndianStock ? 'USD' : instrument?.currency ?? '—';
      const conversionRate = isIndianStock && usdInrRate !== null && Number.isFinite(usdInrRate) && usdInrRate > 0
        ? 1 / usdInrRate
        : isIndianStock ? null : 1;
      const price = prices[entry.instrumentId]?.price ?? null;
      const dailyChange = prices[entry.instrumentId]?.change ?? null;
      return {
        instrumentId: entry.instrumentId,
        ticker: instrument?.symbol || `Instrument ${entry.instrumentId}`,
        name: instrument?.instrumentName ?? '',
        assetClass: instrument?.assetClass ?? '—',
        currency: instrument?.currency ?? '—',
        quantity: entry.quantity,
        price,
        dailyChange,
        dailyChangePercent: prices[entry.instrumentId]?.changePercent ?? null,
        value: entry.value,
        chartValue: entry.chartValue,
        displayCurrency,
        displayPrice: price !== null && conversionRate !== null ? price * conversionRate : null,
        displayDailyChange: dailyChange !== null && conversionRate !== null ? dailyChange * conversionRate : null,
        displayValue: entry.value !== null && conversionRate !== null ? entry.value * conversionRate : null,
        percentage: (weight(entry) / totalWeight) * 100,
        color: this.chartColors[index % this.chartColors.length],
      };
    };

    // Only a few distinct colors exist, so fold the smallest holdings into one slice.
    const visible = entries.length > MAX_SLICES + 1 ? entries.slice(0, MAX_SLICES) : entries;
    const folded = entries.slice(visible.length);
    this.holdingBreakdown = visible.map(toSlice);
    this.holdings = entries.map(toSlice);
    if (folded.length) {
      const foldedWeight = folded.reduce((total, entry) => total + weight(entry), 0);
      this.holdingBreakdown.push({
        instrumentId: -1,
        ticker: `Other (${folded.length})`,
        name: 'Smaller holdings',
        assetClass: '—',
        currency: '—',
        quantity: folded.reduce((total, entry) => total + entry.quantity, 0),
        price: null,
        dailyChange: null,
        dailyChangePercent: null,
        value: this.valueBased ? folded.reduce((total, entry) => total + entry.value!, 0) : null,
        chartValue: this.valueBased ? folded.reduce((total, entry) => total + entry.chartValue!, 0) : null,
        displayCurrency: 'USD',
        displayPrice: null,
        displayDailyChange: null,
        displayValue: this.valueBased ? folded.reduce((total, entry) => total + entry.chartValue!, 0) : null,
        percentage: (foldedWeight / totalWeight) * 100,
        color: OTHER_COLOR,
      });
    }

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
