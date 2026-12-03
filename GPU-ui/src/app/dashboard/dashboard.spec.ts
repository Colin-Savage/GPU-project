import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Dashboard } from './dashboard';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { HoldingsService } from '../services/holdings.service';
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
              { instrumentId: 1, symbol: 'AAPL', instrumentName: 'Apple Inc.', assetClass: 'EQUITY_US' },
              { instrumentId: 2, symbol: 'X:BTC-USD', instrumentName: 'Bitcoin', assetClass: 'CRYPTO' },
            ]),
            getCustomerByEmail: () => of({ clientId: 7 }),
            getHoldings: () => of([
              { userId: 7, instrumentId: 1, quantity: 3 },
              { userId: 7, instrumentId: 2, quantity: 1 },
            ]),
            getQuotes: () => of({ quotes: [{ symbol: 'AAPL', price: 100 }, { symbol: 'X:BTC-USD', price: 700 }] }),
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

  it('should expose all holdings with their live price and market value', () => {
    expect(component.holdings.map(({ ticker, quantity, price, value }) => ({ ticker, quantity, price, value }))).toEqual([
      { ticker: 'X:BTC-USD', quantity: 1, price: 700, value: 700 },
      { ticker: 'AAPL', quantity: 3, price: 100, value: 300 },
    ]);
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
});
