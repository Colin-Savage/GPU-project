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

  it('limits buy quantity to shares affordable with available cash', () => {
    const stock = { instrumentId: 7, symbol: 'ACME', instrumentName: 'Acme', assetClass: 'EQUITY_US' };
    const page = component as unknown as {
      selectedStock: typeof stock;
      orderPrice: number;
      orderSide: 'Buy' | 'Sell';
      quantity: number;
      customer: { cash: number };
      maxQuantity: number;
      updateQuantity: (value: number | string) => void;
    };
    page.selectedStock = stock;
    page.orderPrice = 25;
    page.orderSide = 'Buy';
    page.customer = { cash: 100 };

    expect(page.maxQuantity).toBe(4);
    page.updateQuantity(9);
    expect(page.quantity).toBe(4);
  });

  it('rejects non-positive or non-digit quantities and clears the error when corrected', () => {
    const page = component as unknown as {
      quantity: number;
      quantityText: string;
      quantityInvalid: boolean;
      selectedStock: { instrumentId: number; symbol: string; instrumentName: string; assetClass: string };
      orderPrice: number;
      orderSide: 'Buy' | 'Sell';
      customer: { cash: number };
      updateQuantity: (value: number | string) => void;
    };
    page.selectedStock = { instrumentId: 7, symbol: 'ACME', instrumentName: 'Acme', assetClass: 'EQUITY_US' };
    page.orderPrice = 25;
    page.orderSide = 'Buy';
    page.customer = { cash: 100 };

    page.updateQuantity('-2');
    expect(page.quantityText).toBe('-2');
    expect(page.quantity).toBe(1);
    expect(page.quantityInvalid).toBe(true);
    page.updateQuantity('2.5');
    expect(page.quantityInvalid).toBe(true);
    page.updateQuantity('abc');
    expect(page.quantityInvalid).toBe(true);

    page.updateQuantity(2);
    expect(page.quantity).toBe(2);
    expect(page.quantityInvalid).toBe(false);
  });

  it('loads candle history and filters chart points by the selected timeframe', () => {
    const holdingsService = TestBed.inject(HoldingsService);
    vi.spyOn(holdingsService, 'getQuote').mockReturnValue(of({ quote: { price: 100 } }));
    vi.spyOn(holdingsService, 'getCandles').mockReturnValue(of([
      { date: '2025-01-01', open: 1, high: 2, low: 1, close: 10 },
      { date: '2025-06-01', open: 1, high: 2, low: 1, close: 20 },
      { date: '2025-11-01', open: 1, high: 2, low: 1, close: 30 },
    ]));
    const stock = { instrumentId: 5, symbol: 'ACME', instrumentName: 'Acme', assetClass: 'EQUITY_US' };
    const page = component as unknown as {
      selectStock: (instrument: typeof stock) => void;
      setTimeframe: (timeframe: '5D' | '1M' | '6M' | '1Y') => void;
      chartSeries: { values: readonly number[] }[];
      chartDates: Date[];
    };

    page.selectStock(stock);
    expect(page.chartSeries[0].values).toEqual([10, 20, 30]);
    page.setTimeframe('5D');
    expect(page.chartSeries[0].values).toEqual([10, 20, 30]);
    expect(page.chartDates).toHaveLength(3);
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
