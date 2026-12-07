import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TradingPage } from './trading-page';
import { provideRouter } from '@angular/router';
import { HoldingsService } from '../services/holdings.service';
import { of } from 'rxjs';

describe('TradingPage', () => {
  let component: TradingPage;
  let fixture: ComponentFixture<TradingPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TradingPage],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(TradingPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('formats the selected stock daily change inline with the percentage in parentheses', () => {
    const holdingsService = TestBed.inject(HoldingsService);
    vi.spyOn(holdingsService, 'getQuote').mockReturnValue(of({ quote: { price: 123.45, change: 2.5, changePercent: 2.08 } }));
    const stock = {
      instrumentId: 1,
      symbol: 'ACME',
      instrumentName: 'Acme Corp',
      assetClass: 'EQUITY_US',
      exchange: 'NYSE',
      currency: 'USD',
    };

    const page = component as unknown as {
      searchResults: typeof stock[];
      selectStock: (instrument: typeof stock) => void;
      formatQuoteChange: (symbol: string) => string | null;
    };
    page.searchResults = [stock];
    page.selectStock(stock);
    fixture.detectChanges();

    expect(page.formatQuoteChange(stock.symbol)).toBe('$+2.50 (+2.08%)');
    expect(fixture.nativeElement.textContent).toContain('$+2.50 (+2.08%)');
  });

  it('converts .NS daily dollar change with USDINR while keeping the quote percent unchanged', () => {
    const holdingsService = TestBed.inject(HoldingsService);
    vi.spyOn(holdingsService, 'getQuote').mockImplementation((symbol) => symbol === 'FX:USDINR'
      ? of({ response: { data: { quote: { c: 80 } } } })
      : of({ response: { data: { quote: { c: 2400, d: 40, dp: 1.67 } } } }));
    const stock = {
      instrumentId: 2,
      symbol: 'INFY.NS',
      instrumentName: 'Infosys',
      assetClass: 'EQUITY_IN',
      exchange: 'NSE',
      currency: 'INR',
    };
    const page = component as unknown as {
      selectStock: (instrument: typeof stock) => void;
      formatQuoteChange: (symbol: string) => string | null;
    };

    page.selectStock(stock);
    fixture.detectChanges();

    expect(page.formatQuoteChange(stock.symbol)).toBe('$+0.50 (+1.67%)');
    expect(fixture.nativeElement.textContent).toContain('$+0.50 (+1.67%)');
  });
});
