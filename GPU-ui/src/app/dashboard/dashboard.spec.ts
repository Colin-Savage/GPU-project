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
              { instrumentId: 1, symbol: 'AAPL', assetClass: 'EQUITY' },
              { instrumentId: 2, symbol: 'MSFT', assetClass: 'EQUITY' },
            ]),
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

  it('should build a quantity-based ticker breakdown from the API data', () => {
    expect(component.holdingBreakdown.map(({ ticker }) => ticker)).toEqual(['AAPL', 'MSFT']);
    expect(component.holdingBreakdown.map(({ percentage }) => percentage)).toEqual([75, 25]);
    expect(component.totalQuantity).toBe(4);
    expect(component.chartBackground).toContain('conic-gradient');
  });
});
