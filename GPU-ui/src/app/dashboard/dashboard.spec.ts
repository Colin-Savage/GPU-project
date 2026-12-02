import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Dashboard } from './dashboard';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { HoldingsService } from '../services/holdings.service';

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
            getCustomerByEmail: () => of({ clientId: 7 }),
            getHoldings: () => of([
              { userId: 7, instrumentId: 1, quantity: 3 },
              { userId: 7, instrumentId: 2, quantity: 1 },
            ]),
            getInstruments: () => of([
              { instrumentId: 1, symbol: 'AAPL', assetClass: 'EQUITY_US' },
              { instrumentId: 2, symbol: 'X:BTC-USD', assetClass: 'CRYPTO' },
            ]),
            getOrderHistory: () => of([]),
            getQuotes: () => of({ quotes: [{ symbol: 'AAPL', price: 100 }, { symbol: 'X:BTC-USD', price: 700 }] }),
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
});
