import { ComponentFixture, TestBed } from '@angular/core/testing';
import { OrderHistoryPage } from './order-history-page';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

describe('OrderHistoryPage', () => {
  let component: OrderHistoryPage;
  let fixture: ComponentFixture<OrderHistoryPage>;
  let http: HttpTestingController;

  beforeEach(async () => {
    const tokenPayload = btoa(JSON.stringify({ sub: 'trader@example.com', roles: ['CUSTOMER'] }));
    sessionStorage.setItem('northstar.jwt', `header.${tokenPayload}.signature`);
    await TestBed.configureTestingModule({
      imports: [OrderHistoryPage],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(OrderHistoryPage);
    component = fixture.componentInstance;
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
    sessionStorage.removeItem('northstar.jwt');
    TestBed.resetTestingModule();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('loads customer history through the API and renders the instrument metadata', () => {
    fixture.detectChanges();

    const customer = http.expectOne('/api/customer/email/trader%40example.com');
    expect(customer.request.method).toBe('GET');
    expect(customer.request.headers.get('Authorization')).toBe(
      `Bearer ${sessionStorage.getItem('northstar.jwt')}`,
    );
    customer.flush({ clientId: 42, cash: 500 });

    const history = http.expectOne('/api/logs/history/42');
    const instruments = http.expectOne('/api/instruments');
    expect(history.request.headers.get('Authorization')).toBe(
      `Bearer ${sessionStorage.getItem('northstar.jwt')}`,
    );
    expect(instruments.request.headers.get('Authorization')).toBe(
      `Bearer ${sessionStorage.getItem('northstar.jwt')}`,
    );
    history.flush([
      {
        orderLogId: 100,
        userId: 42,
        instrumentId: 7,
        status: 'FILLED',
        reason: null,
        side: 'BUY',
        quantity: 2,
        submittedAt: '2025-01-02T12:00:00Z',
        executedAt: '2025-01-02T12:00:01Z',
        price: 25,
      },
    ]);
    instruments.flush([
      { instrumentId: 7, symbol: 'ACME', instrumentName: 'Acme Corp', assetClass: 'EQUITY_US' },
    ]);

    fixture.detectChanges();

    expect(component.orders()).toEqual([
      expect.objectContaining({
        orderLogId: 100,
        symbol: 'ACME',
        instrumentName: 'Acme Corp',
        status: 'FILLED',
      }),
    ]);
    expect(fixture.nativeElement.textContent).toContain('ACME');
    expect(fixture.nativeElement.textContent).toContain('Acme Corp');
    expect(fixture.nativeElement.textContent).toContain('FILLED');
  });
});
