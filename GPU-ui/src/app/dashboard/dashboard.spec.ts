import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Dashboard } from './dashboard';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { Holding, HoldingsService, Instrument } from '../services/holdings.service';
import { Router } from '@angular/router';

describe('Dashboard', () => {
  let component: Dashboard;
  let fixture: ComponentFixture<Dashboard>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Dashboard],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: { userEmail: 'demo@example.com' } },
        {
          provide: HoldingsService,
          useValue: {
            getInstruments: () => of([
              { instrumentId: 1, symbol: 'AAPL', instrumentName: 'Apple Inc.', assetClass: 'EQUITY_US', exchange: 'NASDAQGS', currency: 'USD' },
              { instrumentId: 2, symbol: 'X:BTC-USD', instrumentName: 'Bitcoin', assetClass: 'CRYPTO', exchange: 'CRYPTO', currency: 'USD' },
            ]),
            getCustomerByEmail: () => of({ clientId: 7 }),
            getHoldings: () => of([
              { userId: 7, instrumentId: 1, quantity: 3 },
              { userId: 7, instrumentId: 2, quantity: 1 },
            ]),
            getQuotes: () => of({ quotes: [
              { symbol: 'AAPL', price: 100, change: 2.5, changePercent: 2.56 },
              { symbol: 'X:BTC-USD', price: 700, change: -12, changePercent: -1.69 },
            ] }),
            getQuote: (symbol: string) => of({ quote: { symbol, price: 123.45 } }),
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(Dashboard);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should weight the breakdown by market value', () => {
    expect(component.holdingBreakdown.map(({ ticker }) => ticker)).toEqual(['X:BTC-USD', 'AAPL']);
    expect(component.holdingBreakdown.map(({ percentage }) => percentage)).toEqual([70, 30]);
    expect(component.totalValue).toBe(1000);
    expect(component.chartBackground).toContain('conic-gradient');
  });

  it('should expose holdings with live price, daily changes, and database metadata', () => {
    expect(component.holdings.map(({ ticker, quantity, price, dailyChange, dailyChangePercent, value, assetClass, currency }) => ({ ticker, quantity, price, dailyChange, dailyChangePercent, value, assetClass, currency }))).toEqual([
      { ticker: 'X:BTC-USD', quantity: 1, price: 700, dailyChange: -12, dailyChangePercent: -1.69, value: 700, assetClass: 'CRYPTO', currency: 'USD' },
      { ticker: 'AAPL', quantity: 3, price: 100, dailyChange: 2.5, dailyChangePercent: 2.56, value: 300, assetClass: 'EQUITY_US', currency: 'USD' },
    ]);
    expect(component.portfolioDailyChange).toBe(-9.5);
    expect(component.portfolioDailyChangePercent).toBeCloseTo(0.87);
    expect(component.portfolioChangeCurrency).toBe('USD');
  });

  it('converts .NS holding display values from INR to USD using the FX:USDINR rate', () => {
    const indianInstrument: Instrument = {
      instrumentId: 3,
      symbol: 'INFY.NS',
      instrumentName: 'Infosys',
      assetClass: 'EQUITY_IN',
      exchange: 'NSE',
      currency: 'INR',
    };
    const indianHolding: Holding = { userId: 7, instrumentId: 3, quantity: 2 };
    const internals = component as unknown as {
      setBreakdown: (holdings: Holding[], instruments: Instrument[], prices: Record<number, { price: number; change: number; changePercent: number }>, usdInrRate: number) => void;
    };

    internals.setBreakdown([indianHolding], [indianInstrument], {
      3: { price: 1500, change: 30, changePercent: 2 },
    }, 75);

    expect(component.holdings[0].currency).toBe('INR');
    expect(component.holdings[0].displayCurrency).toBe('USD');
    expect(component.holdings[0].displayPrice).toBe(20);
    expect(component.holdings[0].displayDailyChange).toBeCloseTo(0.4);
    expect(component.holdings[0].displayValue).toBe(40);
  });

  it('converts .BO holding values for both chart allocation and My Holdings display', () => {
    const indianInstrument: Instrument = {
      instrumentId: 4,
      symbol: 'RELIANCE.BO',
      instrumentName: 'Reliance Industries',
      assetClass: 'EQUITY_IN',
      exchange: 'BSE',
      currency: 'INR',
    };
    const indianHolding: Holding = { userId: 7, instrumentId: 4, quantity: 3 };
    const internals = component as unknown as {
      setBreakdown: (holdings: Holding[], instruments: Instrument[], prices: Record<number, { price: number; change: number; changePercent: number }>, usdInrRate: number) => void;
    };

    internals.setBreakdown([indianHolding], [indianInstrument], {
      4: { price: 2500, change: 25, changePercent: 1 },
    }, 80);

    expect(component.valueBased).toBe(true);
    expect(component.holdingBreakdown[0].chartValue).toBe(93.75);
    expect(component.holdings[0].displayCurrency).toBe('USD');
    expect(component.holdings[0].displayPrice).toBe(31.25);
    expect(component.holdings[0].displayValue).toBe(93.75);
  });

  it('filters instruments using ticker, name, and selected market', () => {
    component.marketFilter = 'CRYPTO';
    component.instrumentSearchTerm = 'bitcoin';
    expect(component.searchResults.map(({ symbol }) => symbol)).toEqual(['X:BTC-USD']);
  });

  it('fetches a live quote on selection and routes only when the arrow action is used', () => {
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const instrument = component.instruments[0];

    component.selectInstrument(instrument);
    expect(component.selectedInstrumentQuote).toBe(123.45);
    expect(component.isLoadingInstrumentQuote).toBe(false);

    component.openInstrument(instrument);

    expect(navigateSpy).toHaveBeenCalledWith(['/trade'], {
      queryParams: { symbol: 'AAPL', quote: 123.45 },
    });
  });

  it('extracts live prices from nested Fauxnance quote responses', () => {
    const holdingsService = TestBed.inject(HoldingsService);
    vi.spyOn(holdingsService, 'getQuote').mockReturnValue(of({ data: { quote: { price: 42.5 } } }));

    component.selectInstrument(component.instruments[0]);

    expect(component.selectedInstrumentQuote).toBe(42.5);
    expect(component.isLoadingInstrumentQuote).toBe(false);
    expect(component.instrumentQuoteError).toBe('');
  });

  it('converts an Indian instrument search quote to USD before displaying and opening Trade', () => {
    const holdingsService = TestBed.inject(HoldingsService);
    const getQuoteSpy = vi.spyOn(holdingsService, 'getQuote').mockImplementation((symbol) => of({
      quote: { symbol, price: symbol === 'FX:USDINR' ? 80 : 2400 },
    }));
    const instrument: Instrument = {
      instrumentId: 9,
      symbol: 'TCS.BO',
      instrumentName: 'Tata Consultancy Services',
      assetClass: 'EQUITY_IN',
      exchange: 'BSE',
      currency: 'INR',
    };
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate').mockResolvedValue(true);

    component.selectInstrument(instrument);

    expect(getQuoteSpy).toHaveBeenNthCalledWith(1, 'TCS.BO');
    expect(getQuoteSpy).toHaveBeenNthCalledWith(2, 'FX:USDINR');
    expect(component.selectedInstrumentQuote).toBe(30);
    expect(component.isLoadingInstrumentQuote).toBe(false);

    component.openInstrument(instrument);
    expect(navigateSpy).toHaveBeenCalledWith(['/trade'], {
      queryParams: { symbol: 'TCS.BO', quote: 30 },
    });
  });

  it('shows selected Indian search quote daily change in USD and preserves quote percent', () => {
    const holdingsService = TestBed.inject(HoldingsService);
    vi.spyOn(holdingsService, 'getQuote').mockImplementation((symbol) => of({
      response: { data: { quote: symbol === 'FX:USDINR'
        ? { c: 80 }
        : { c: 2400, d: -40, dp: -1.67 } } },
    }));
    const instrument: Instrument = {
      instrumentId: 10,
      symbol: 'INFY.NS',
      instrumentName: 'Infosys',
      assetClass: 'EQUITY_IN',
      exchange: 'NSE',
      currency: 'INR',
    };

    component.instruments = [...component.instruments, instrument];
    component.searchPerformed = true;
    component.selectInstrument(instrument);
    fixture.detectChanges();

    expect(component.selectedInstrumentQuote).toBe(30);
    expect(component.selectedInstrumentDailyChange).toEqual({ change: -0.5, changePercent: -1.67 });
    expect(component.formatSelectedInstrumentChange()).toBe('$-0.50 (-1.67%)');
    expect(fixture.nativeElement.textContent).toContain('$-0.50 (-1.67%)');
  });
});
