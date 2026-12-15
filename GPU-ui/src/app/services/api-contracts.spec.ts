import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { AuthService } from './auth.service';
import { CommercialService } from './commercial.service';
import { CustomerService } from './customer.service';
import { HoldingsService } from './holdings.service';
import { PasswordResetService } from './password-reset.service';
import { SupportCustomerService } from './support-customer.service';

describe('frontend API contracts', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    sessionStorage.setItem('northstar.jwt', 'test-token');
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
    sessionStorage.removeItem('northstar.jwt');
    TestBed.resetTestingModule();
  });

  it('posts login credentials and stores the token returned by the backend', () => {
    const auth = TestBed.inject(AuthService);
    let completed = false;

    auth.login('user@example.com', 'correct horse battery staple').subscribe(() => {
      completed = true;
    });

    const request = http.expectOne('/api/auth/login');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      email: 'user@example.com',
      password: 'correct horse battery staple',
    });
    request.flush({ token: 'signed-token' });

    expect(completed).toBe(true);
    expect(auth.token).toBe('signed-token');
  });

  it('creates customers with the backend request shape', () => {
    const customer = TestBed.inject(CustomerService);
    const payload = {
      firstName: 'Ada',
      lastName: 'Lovelace',
      email: 'ada@example.com',
      password: 'secure-password',
      role: 'CUSTOMER' as const,
    };

    customer.createCustomer(payload).subscribe();

    const request = http.expectOne('/api/customer');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(payload);
    request.flush({
      customerId: 42,
      email: payload.email,
      createdAt: '2025-01-01',
      accountStatus: 'ACTIVE',
      role: 'CUSTOMER',
    });
  });

  it('sends password reset requests and confirmation fields to their respective endpoints', () => {
    const reset = TestBed.inject(PasswordResetService);

    reset.requestCode('user@example.com').subscribe();
    const requestCode = http.expectOne('/api/auth/password-reset/request');
    expect(requestCode.request.method).toBe('POST');
    expect(requestCode.request.body).toEqual({ email: 'user@example.com' });
    requestCode.flush({ message: 'A reset code was sent.' });

    reset.resetPassword('user@example.com', '123456', 'new-secure-password').subscribe();
    const confirm = http.expectOne('/api/auth/password-reset/confirm');
    expect(confirm.request.method).toBe('POST');
    expect(confirm.request.body).toEqual({
      email: 'user@example.com',
      code: '123456',
      password: 'new-secure-password',
    });
    confirm.flush({ message: 'Password reset successfully.' });
  });

  it('uses the customer, holding, history, market-data, and order endpoints with bearer authorization', () => {
    const holdings = TestBed.inject(HoldingsService);
    const headers = { Authorization: 'Bearer test-token' };
    const checkGet = (url: string, call: () => void) => {
      call();
      const request = http.expectOne(url);
      expect(request.request.method).toBe('GET');
      expect(request.request.headers.get('Authorization')).toBe(headers.Authorization);
      request.flush([]);
    };

    checkGet('/api/customer/email/user%2Btest%40example.com', () => {
      holdings.getCustomerByEmail('user+test@example.com').subscribe();
    });
    checkGet('/api/customer/42', () => holdings.getCustomerById(42).subscribe());
    checkGet('/api/holdings/42', () => holdings.getHoldings(42).subscribe());
    checkGet('/api/logs/history/42', () => holdings.getOrderHistory(42).subscribe());
    checkGet('/api/fauxnance/quotes/AAPL,FX%3AUSDINR', () =>
      holdings.getQuotes(['AAPL', 'FX:USDINR']).subscribe(),
    );
    checkGet('/api/fauxnance/quote/BRK.B', () => holdings.getQuote('BRK.B').subscribe());
    checkGet('/api/fauxnance/candles/BRK.B', () => holdings.getCandles('BRK.B').subscribe());
    checkGet('/api/instruments', () => holdings.getInstruments().subscribe());

    holdings.addCash(42).subscribe();
    const addCash = http.expectOne('/api/holdings/add-cash/42');
    expect(addCash.request.method).toBe('POST');
    expect(addCash.request.body).toBeNull();
    expect(addCash.request.headers.get('Authorization')).toBe(headers.Authorization);
    addCash.flush(null);

    const order = { userId: 42, instrumentId: 7, side: 'BUY' as const, quantity: 3, price: 25 };
    let createdStatus: number | undefined;
    holdings.placeOrder('BUY', order).subscribe((response) => {
      createdStatus = response.status;
    });
    const buy = http.expectOne('/api/holdings/buy');
    expect(buy.request.method).toBe('POST');
    expect(buy.request.body).toEqual(order);
    expect(buy.request.headers.get('Authorization')).toBe(headers.Authorization);
    buy.flush({ orderLogId: 10 }, { status: 201, statusText: 'Created' });
    expect(createdStatus).toBe(201);

    const sellOrder = { ...order, side: 'SELL' as const };
    holdings.placeOrder('SELL', sellOrder).subscribe();
    const sell = http.expectOne('/api/holdings/sell');
    expect(sell.request.method).toBe('POST');
    expect(sell.request.body).toEqual(sellOrder);
    expect(sell.request.headers.get('Authorization')).toBe(headers.Authorization);
    sell.flush({ orderLogId: 11 }, { status: 201, statusText: 'Created' });
  });

  it('calls commercial endpoints with authorization and encodes quote symbols', () => {
    const commercial = TestBed.inject(CommercialService);
    const requests: Array<[string, () => void]> = [
      ['/api/analyst/all-customers', () => commercial.getAllCustomers().subscribe()],
      ['/api/analyst/all-logs', () => commercial.getAllLogs().subscribe()],
      ['/api/analyst/all-instruments', () => commercial.getInstruments().subscribe()],
      ['/api/analyst/holdings/42', () => commercial.getHoldings(42).subscribe()],
      [
        '/api/fauxnance/quotes/AAPL,FX%3AUSDINR',
        () => commercial.getQuotes(['AAPL', 'FX:USDINR']).subscribe(),
      ],
    ];

    for (const [url, call] of requests) {
      call();
      const request = http.expectOne(url);
      expect(request.request.method).toBe('GET');
      expect(request.request.headers.get('Authorization')).toBe('Bearer test-token');
      request.flush([]);
    }
  });

  it('searches customer accounts using the query parameter and bearer authorization', () => {
    const support = TestBed.inject(SupportCustomerService);

    support.search(' Ada Lovelace ').subscribe();

    const request = http.expectOne(
      (candidate) =>
        candidate.url === '/api/customer/search' &&
        candidate.params.get('query') === ' Ada Lovelace ',
    );
    expect(request.request.method).toBe('GET');
    expect(request.request.headers.get('Authorization')).toBe('Bearer test-token');
    request.flush([]);
  });
});
