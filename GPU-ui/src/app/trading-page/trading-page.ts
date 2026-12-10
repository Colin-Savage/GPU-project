import { ChangeDetectorRef, Component, DestroyRef, OnInit, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AccountChip } from '../account-chip/account-chip';
import { AuthService } from '../services/auth.service';
import { CustomerIdentity, Holding, HoldingsService, Instrument } from '../services/holdings.service';
import { DevCashService } from '../services/dev-cash.service';
import { MarketStatusService } from '../services/market-status.service';
import { WorkspaceNav } from '../workspace-nav/workspace-nav';
import { StaffSidebar } from '../staff-sidebar/staff-sidebar';
import { LineChart } from '../charts/line-chart';
import { ChartSeries } from '../charts/chart-utils';
import { MarketCandle } from '../services/holdings.service';
import { forkJoin, map } from 'rxjs';

const isIndianMarketSymbol = (symbol: string): boolean => /\.(NS|BO)$/i.test(symbol);

@Component({
  imports: [FormsModule, RouterLink, AccountChip, WorkspaceNav, StaffSidebar, LineChart],
  selector: 'app-trading-page',
  styleUrl: './trading-page.css',
  templateUrl: './trading-page.html',
})
export class TradingPage implements OnInit {
  protected readonly currentDate = new Intl.DateTimeFormat('en-US', {
    weekday: 'long', month: 'long', day: 'numeric', year: 'numeric',
  }).format(new Date()).toUpperCase();
  private readonly auth = inject(AuthService);
  private readonly holdingsService = inject(HoldingsService);
  private readonly route = inject(ActivatedRoute);
  protected readonly marketIsOpen = inject(MarketStatusService).isOpen;
  protected readonly devCash = inject(DevCashService);
  private readonly destroyRef = inject(DestroyRef);
  // The app is zoneless, so async callbacks must request a render explicitly.
  private readonly cdr = inject(ChangeDetectorRef);

  protected instruments: Instrument[] = [];
  protected instrumentsError = '';
  protected customer: CustomerIdentity | null = null;
  protected holdings: Holding[] = [];
  protected candles: MarketCandle[] = [];
  protected isLoadingCandles = false;
  protected candleError = '';
  protected selectedTimeframe: '5D' | '1M' | '6M' | '1Y' = '1Y';
  protected readonly timeframes = ['5D', '1M', '6M', '1Y'] as const;

  protected searchTerm = '';
  protected marketFilter = 'ALL';
  protected resultsLimit = 'ALL';
  protected readonly limits = [
    { value: '5', label: 'Show 5' },
    { value: '10', label: 'Show 10' },
    { value: '15', label: 'Show 15' },
    { value: '20', label: 'Show 20' },
    { value: 'ALL', label: 'Show all' },
  ];
  protected readonly markets = [
    { value: 'ALL', label: 'All markets' },
    { value: 'EQUITY_US', label: 'United States' },
    { value: 'EQUITY_IN', label: 'India' },
    { value: 'FX', label: 'Foreign Exchange' },
    { value: 'CRYPTO', label: 'Crypto' },
  ];
  protected readonly formatChartPrice = (value: number): string => `$${value.toFixed(2)}`;
  protected readonly formatChartAxis = (value: number): string => `$${value.toFixed(value >= 100 ? 0 : 2)}`;
  protected searchPerformed = false;
  protected searchResults: Instrument[] = [];
  protected selectedStock: Instrument | null = null;
  protected quantity = 1;
  protected quantityText = '1';
  protected orderPrice = 0;
  protected quotes: Record<string, number | 'error' | undefined> = {};
  protected quoteChanges: Record<string, { change: number | null; changePercent: number | null }> = {};
  protected orderSide: 'Buy' | 'Sell' = 'Buy';
  protected orderMessage = '';
  protected orderError = false;
  protected quantityInvalid = false;
  protected isSubmitting = false;
  protected confirming = false;
  protected isSupportView = false;
  protected supportAccountName = '';
  protected supportUserId: number | null = null;
  protected supportQueryParams: Record<string, string | number> | null = null;

  protected get brandHomePath(): string {
    return this.auth.userRole === 'SUPPORT' ? '/support' : this.auth.userRole === 'COMPLIANCE' ? '/compliance' : '/dashboard';
  }

  protected get isCustomer(): boolean {
    return this.auth.userRole === 'CUSTOMER';
  }

  protected get isStaffUser(): boolean {
    return this.auth.userRole === 'SUPPORT' || this.auth.userRole === 'COMPLIANCE';
  }

  ngOnInit(): void {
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
    this.holdingsService.getInstruments().subscribe({
      next: (instruments) => {
        this.instruments = instruments;
        const requestedSymbol = this.route.snapshot.queryParamMap.get('symbol');
        const requestedInstrument = requestedSymbol
          ? instruments.find((instrument) => instrument.symbol.toLowerCase() === requestedSymbol.toLowerCase())
          : undefined;
        if (requestedInstrument) {
          const requestedQuote = Number(this.route.snapshot.queryParamMap.get('quote'));
          this.selectStock(requestedInstrument, Number.isFinite(requestedQuote) && requestedQuote > 0 ? requestedQuote : undefined);
        }
        this.cdr.markForCheck();
      },
      error: () => {
        this.instrumentsError = 'Instruments could not be loaded. Please try again later.';
        this.cdr.markForCheck();
      },
    });
    this.loadCustomer();
    this.devCash.cashAdded$.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => this.loadCustomer());
  }

  protected get ownedQuantity(): number {
    if (!this.selectedStock) {
      return 0;
    }
    return this.holdings.find((h) => h.instrumentId === this.selectedStock!.instrumentId)?.quantity ?? 0;
  }

  protected searchStocks(): void {
    const query = this.searchTerm.trim().toLowerCase();
    this.searchPerformed = true;
    this.selectedStock = null;
    this.orderMessage = '';
    this.searchResults = this.instruments
      .filter((i) => this.marketFilter === 'ALL' || i.assetClass === this.marketFilter)
      .filter((i) => !query ||
        i.symbol.toLowerCase().includes(query) ||
        (i.instrumentName ?? '').toLowerCase().includes(query) ||
        i.assetClass.toLowerCase().includes(query));
    if (this.resultsLimit !== 'ALL') {
      this.searchResults = this.searchResults.slice(0, Number(this.resultsLimit));
    }
  }

  protected selectStock(stock: Instrument, initialQuote?: number): void {
    this.confirming = false;
    this.selectedStock = stock;
    this.searchTerm = stock.symbol;
    this.searchPerformed = false;
    this.orderMessage = '';
    this.candles = [];
    this.candleError = '';
    this.selectedTimeframe = '1Y';
    this.loadCandles(stock.symbol);
    const isIndianStock = isIndianMarketSymbol(stock.symbol);
    const cached = this.quotes[stock.symbol];
    this.orderPrice = isIndianStock ? 0 : initialQuote ?? (typeof cached === 'number' ? cached : 0);
    if (initialQuote !== undefined && !isIndianStock) this.quotes[stock.symbol] = initialQuote;
    this.loadQuote(stock.symbol, true);
  }

  protected get chartDates(): Date[] {
    return this.filteredCandles.map((candle) => new Date(`${candle.date}T00:00:00`));
  }

  protected get chartSeries(): ChartSeries[] {
    return this.filteredCandles.length ? [{
      name: this.selectedStock?.symbol ?? 'Close',
      color: '#176b4a',
      values: this.filteredCandles.map((candle) => candle.close),
    }] : [];
  }

  private get filteredCandles(): MarketCandle[] {
    const ranges: Record<typeof this.selectedTimeframe, number> = { '5D': 5, '1M': 22, '6M': 126, '1Y': 252 };
    return this.candles.slice(-ranges[this.selectedTimeframe]);
  }

  protected setTimeframe(timeframe: typeof this.selectedTimeframe): void {
    this.selectedTimeframe = timeframe;
  }

  private loadCandles(symbol: string): void {
    this.isLoadingCandles = true;
    const candleRequest = isIndianMarketSymbol(symbol)
      ? forkJoin({ stock: this.holdingsService.getCandles(symbol), fx: this.holdingsService.getCandles('FX:USDINR') }).pipe(
        map(({ stock, fx }) => this.convertIndianCandles(this.extractCandles(stock), this.extractCandles(fx))),
      )
      : this.holdingsService.getCandles(symbol).pipe(map((body) => this.extractCandles(body)));
    candleRequest.subscribe({
      next: (candles) => {
        if (this.selectedStock?.symbol !== symbol) return;
        this.candles = candles;
        this.candleError = this.candles.length ? '' : 'No price history is available for this symbol.';
        this.isLoadingCandles = false;
        this.cdr.markForCheck();
      },
      error: () => {
        if (this.selectedStock?.symbol !== symbol) return;
        this.candles = [];
        this.candleError = 'Could not load price history.';
        this.isLoadingCandles = false;
        this.cdr.markForCheck();
      },
    });
  }

  private extractCandles(body: unknown): MarketCandle[] {
    const findArray = (value: unknown, depth = 0): unknown[] | null => {
      if (depth > 5 || !value || typeof value !== 'object') return null;
      if (Array.isArray(value)) {
        if (value.every((item) => item && typeof item === 'object' && 'date' in item && 'close' in item)) return value;
        for (const item of value) {
          const found = findArray(item, depth + 1);
          if (found) return found;
        }
        return null;
      }
      for (const [key, nested] of Object.entries(value)) {
        if (['candles', 'data', 'results', 'history'].includes(key.toLowerCase())) {
          const found = findArray(nested, depth + 1);
          if (found) return found;
        }
      }
      return null;
    };
    return (findArray(body) ?? []).flatMap((raw): MarketCandle[] => {
      const candle = raw as Partial<MarketCandle>;
      const open = Number(candle.open);
      const high = Number(candle.high);
      const low = Number(candle.low);
      const close = Number(candle.close);
      if (typeof candle.date !== 'string' || !Number.isFinite(Date.parse(candle.date)) || ![open, high, low, close].every(Number.isFinite)) return [];
      return [{ ...candle, date: candle.date, open, high, low, close } as MarketCandle];
    }).sort((a, b) => a.date.localeCompare(b.date));
  }

  private convertIndianCandles(stockCandles: MarketCandle[], fxCandles: MarketCandle[]): MarketCandle[] {
    const usdInrByDate = new Map(fxCandles.map((candle) => [candle.date.slice(0, 10), candle.close]));
    return stockCandles.flatMap((candle) => {
      const rate = usdInrByDate.get(candle.date.slice(0, 10));
      return rate && rate > 0
        ? [{ ...candle, open: candle.open / rate, high: candle.high / rate, low: candle.low / rate, close: candle.close / rate, adjclose: candle.adjclose === undefined ? undefined : candle.adjclose / rate }]
        : [];
    });
  }

  protected formatQuoteChange(symbol: string): string | null {
    const change = this.quoteChanges[symbol];
    if (!change || change.change === null || change.changePercent === null) return null;
    const dollarSign = change.change >= 0 ? '+' : '-';
    const percentSign = change.changePercent >= 0 ? '+' : '-';
    return `$${dollarSign}${Math.abs(change.change).toFixed(2)} (${percentSign}${Math.abs(change.changePercent).toFixed(2)}%)`;
  }

  private loadQuote(symbol: string, force = false): void {
    if (!force && this.quotes[symbol] !== undefined && this.quotes[symbol] !== 'error') {
      return;
    }
    this.holdingsService.getQuote(symbol).subscribe({
      next: (body) => {
        const price = this.extractPrice(body);
        const change = this.extractQuoteChange(body);
        if (price === null) {
          this.quotes[symbol] = 'error';
          this.cdr.markForCheck();
          return;
        }
        if (isIndianMarketSymbol(symbol)) {
          this.holdingsService.getQuote('FX:USDINR').subscribe({
            next: (fxBody) => {
              const usdInrRate = this.extractPrice(fxBody);
              const usdPrice = usdInrRate !== null && usdInrRate > 0 ? price / usdInrRate : null;
              this.quotes[symbol] = usdPrice !== null ? usdPrice : 'error';
              this.quoteChanges[symbol] = {
                change: change.change !== null && usdInrRate !== null && usdInrRate > 0 ? change.change / usdInrRate : null,
                changePercent: change.changePercent,
              };
              if (usdPrice !== null && this.selectedStock?.symbol === symbol) {
                this.orderPrice = usdPrice;
              }
              this.cdr.markForCheck();
            },
            error: () => {
              this.quotes[symbol] = 'error';
              this.cdr.markForCheck();
            },
          });
          return;
        }
        this.quotes[symbol] = price;
        this.quoteChanges[symbol] = change;
        if (this.selectedStock?.symbol === symbol) {
          this.orderPrice = price;
        }
        this.cdr.markForCheck();
      },
      error: () => {
        this.quotes[symbol] = 'error';
        this.cdr.markForCheck();
      },
    });
  }

  private extractQuoteChange(body: Record<string, unknown>): { change: number | null; changePercent: number | null } {
    return {
      change: this.findQuoteNumber(body, ['change', 'changeAmount', 'd']),
      changePercent: this.findQuoteNumber(body, ['changePercent', 'change_percentage', 'dp']),
    };
  }

  private extractPrice(body: Record<string, unknown>): number | null {
    return this.findQuoteNumber(body, ['price', 'lastPrice', 'last', 'currentPrice', 'regularMarketPrice', 'c'], true);
  }

  private findQuoteNumber(body: unknown, keys: string[], positiveOnly = false, depth = 0): number | null {
    if (!body || typeof body !== 'object' || depth > 6) return null;
    if (Array.isArray(body)) {
      for (const entry of body) {
        const found = this.findQuoteNumber(entry, keys, positiveOnly, depth + 1);
        if (found !== null) return found;
      }
      return null;
    }

    const source = body as Record<string, unknown>;
    for (const key of keys) {
      const value = Number(source[key]);
      if (source[key] != null && Number.isFinite(value) && (!positiveOnly || value > 0)) return value;
    }
    for (const value of Object.values(source)) {
      if (value && typeof value === 'object') {
        const found = this.findQuoteNumber(value, keys, positiveOnly, depth + 1);
        if (found !== null) return found;
      }
    }
    return null;
  }

  protected setOrderSide(side: 'Buy' | 'Sell'): void {
    this.confirming = false;
    this.orderSide = side;
    this.updateQuantity(this.quantity);
    this.orderMessage = '';
  }

  protected get estimatedTotal(): number {
    return Math.max(0, Number(this.quantity) || 0) * Math.max(0, Number(this.orderPrice) || 0);
  }

  protected get maxQuantity(): number {
    if (!this.selectedStock || this.orderPrice <= 0) return 0;
    if (this.orderSide === 'Sell') return Math.max(0, Math.floor(this.ownedQuantity));
    return Math.max(0, Math.floor(Math.max(0, Number(this.customer?.cash) || 0) / this.orderPrice));
  }

  protected updateQuantity(value: number | string): void {
    const text = String(value);
    this.quantityText = text;
    if (!/^[1-9]\d*$/.test(text)) {
      this.quantityInvalid = true;
      this.confirming = false;
      return;
    }
    this.quantityInvalid = false;
    const quantity = Number(text);
    this.quantity = this.maxQuantity < 1
      ? 1
      : Number.isFinite(quantity) ? Math.min(this.maxQuantity, Math.max(1, quantity)) : 1;
    this.quantityText = String(this.quantity);
  }

  protected submitOrder(): void {
    this.confirming = false;
    const quantity = Number(this.quantity);
    const price = Number(this.orderPrice);
    if (!this.selectedStock || !this.customer || !Number.isInteger(quantity) || quantity < 1 || price <= 0) {
      this.setMessage('Enter a positive whole-number quantity using digits only, and a valid price.', true);
      return;
    }

    const side = this.orderSide === 'Buy' ? 'BUY' : 'SELL';
    const symbol = this.selectedStock.symbol;
    this.isSubmitting = true;
    this.cdr.detectChanges();
    this.holdingsService.placeOrder(side, {
      userId: this.customer.clientId,
      instrumentId: this.selectedStock.instrumentId,
      side,
      quantity,
      price,
    }).subscribe({
      next: (response) => {
        this.isSubmitting = false;
        if (response.status !== 201) {
          this.setMessage('Order was not completed. Please check your order history.', true);
          this.loadCustomer();
          return;
        }
        this.setMessage(`${this.orderSide} order accepted: ${quantity} ${symbol} at $${price.toFixed(2)} each.`, false);
        this.loadCustomer();
      },
      error: (err) => {
        this.isSubmitting = false;
        const detail = err?.error?.message ?? err?.error?.error;
        this.setMessage(`Order rejected${detail ? `: ${detail}` : '. Please check your cash or holdings and try again.'}`, true);
        this.loadCustomer();
      },
    });
  }

  private loadCustomer(): void {
    if (this.isSupportView && this.supportUserId !== null) {
      this.holdingsService.getCustomerById(this.supportUserId).subscribe({
        next: (customer) => this.loadCustomerData(customer),
        error: () => {
          this.customer = null;
          this.cdr.markForCheck();
        },
      });
      return;
    }
    const email = this.auth.userEmail;
    if (!email) {
      return;
    }
    this.holdingsService.getCustomerByEmail(email).subscribe({
      next: (customer) => {
        this.loadCustomerData(customer);
      },
    });
  }

  private loadCustomerData(customer: CustomerIdentity): void {
    this.customer = customer;
    this.cdr.markForCheck();
    this.holdingsService.getHoldings(customer.clientId).subscribe({
      next: (holdings) => {
        this.holdings = holdings;
        this.cdr.markForCheck();
      },
      error: () => {
        this.holdings = [];
        this.cdr.markForCheck();
      },
    });
  }

  private setMessage(message: string, isError: boolean): void {
    this.orderMessage = message;
    this.orderError = isError;
    this.cdr.markForCheck();
    this.cdr.detectChanges();
  }
}
