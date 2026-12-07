import { ChangeDetectorRef, Component, DestroyRef, OnInit, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AccountChip } from '../account-chip/account-chip';
import { AuthService } from '../services/auth.service';
import { CustomerIdentity, Holding, HoldingsService, Instrument } from '../services/holdings.service';
import { DevCashService } from '../services/dev-cash.service';
import { WorkspaceNav } from '../workspace-nav/workspace-nav';

const isIndianMarketSymbol = (symbol: string): boolean => /\.(NS|BO)$/i.test(symbol);

@Component({
  imports: [FormsModule, RouterLink, AccountChip, WorkspaceNav],
  selector: 'app-trading-page',
  styleUrl: './trading-page.css',
  templateUrl: './trading-page.html',
})
export class TradingPage implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly holdingsService = inject(HoldingsService);
  private readonly route = inject(ActivatedRoute);
  protected readonly devCash = inject(DevCashService);
  private readonly destroyRef = inject(DestroyRef);
  // The app is zoneless, so async callbacks must request a render explicitly.
  private readonly cdr = inject(ChangeDetectorRef);

  protected instruments: Instrument[] = [];
  protected instrumentsError = '';
  protected customer: CustomerIdentity | null = null;
  protected holdings: Holding[] = [];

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
    { value: 'EQUITY_IN', label: 'Indian' },
    { value: 'FX', label: 'Foreign Exchange' },
    { value: 'CRYPTO', label: 'Crypto' },
  ];
  protected searchPerformed = false;
  protected searchResults: Instrument[] = [];
  protected selectedStock: Instrument | null = null;
  protected quantity = 1;
  protected orderPrice = 0;
  protected quotes: Record<string, number | 'error' | undefined> = {};
  protected orderSide: 'Buy' | 'Sell' = 'Buy';
  protected orderMessage = '';
  protected orderError = false;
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

  ngOnInit(): void {
    const params = this.route.snapshot.queryParamMap;
    const supportUserId = Number(params.get('supportUserId'));
    if (this.auth.userRole === 'SUPPORT' && Number.isInteger(supportUserId) && supportUserId > 0) {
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
    this.searchResults = [];
    this.searchPerformed = false;
    this.orderMessage = '';
    const isIndianStock = isIndianMarketSymbol(stock.symbol);
    const cached = this.quotes[stock.symbol];
    this.orderPrice = isIndianStock ? 0 : initialQuote ?? (typeof cached === 'number' ? cached : 0);
    if (isIndianStock) {
      this.loadQuote(stock.symbol, true);
    } else if (initialQuote !== undefined) {
      this.quotes[stock.symbol] = initialQuote;
    } else {
      this.loadQuote(stock.symbol, true);
    }
  }

  private loadQuote(symbol: string, force = false): void {
    if (!force && this.quotes[symbol] !== undefined && this.quotes[symbol] !== 'error') {
      return;
    }
    this.holdingsService.getQuote(symbol).subscribe({
      next: (body) => {
        const price = this.extractPrice(body);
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

  private extractPrice(body: Record<string, unknown>): number | null {
    const source = (body?.['quote'] ?? body?.['data'] ?? body) as Record<string, unknown>;
    for (const key of ['price', 'lastPrice', 'last', 'currentPrice', 'regularMarketPrice', 'c']) {
      const value = Number(source?.[key]);
      if (source?.[key] != null && Number.isFinite(value) && value > 0) {
        return value;
      }
    }
    return null;
  }

  protected setOrderSide(side: 'Buy' | 'Sell'): void {
    this.confirming = false;
    this.orderSide = side;
    this.orderMessage = '';
  }

  protected get estimatedTotal(): number {
    return Math.max(0, Number(this.quantity) || 0) * Math.max(0, Number(this.orderPrice) || 0);
  }

  protected submitOrder(): void {
    this.confirming = false;
    const quantity = Number(this.quantity);
    const price = Number(this.orderPrice);
    if (!this.selectedStock || !this.customer || !Number.isInteger(quantity) || quantity < 1 || price <= 0) {
      this.setMessage('Choose an instrument and enter a whole-number quantity and a valid price.', true);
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
