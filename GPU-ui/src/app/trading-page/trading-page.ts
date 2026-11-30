import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AccountChip } from '../account-chip/account-chip';
import { AuthService } from '../services/auth.service';
import { CustomerIdentity, Holding, HoldingsService, Instrument } from '../services/holdings.service';
import { WorkspaceNav } from '../workspace-nav/workspace-nav';

@Component({
  imports: [FormsModule, RouterLink, AccountChip, WorkspaceNav],
  selector: 'app-trading-page',
  styleUrl: './trading-page.css',
  templateUrl: './trading-page.html',
})
export class TradingPage implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly holdingsService = inject(HoldingsService);
  private readonly router = inject(Router);
  // The app is zoneless, so async callbacks must request a render explicitly.
  private readonly cdr = inject(ChangeDetectorRef);

  protected instruments: Instrument[] = [];
  protected instrumentsError = '';
  protected customer: CustomerIdentity | null = null;
  protected holdings: Holding[] = [];

  protected searchTerm = '';
  protected searchPerformed = false;
  protected searchResults: Instrument[] = [];
  protected selectedStock: Instrument | null = null;
  protected quantity = 1;
  protected orderPrice = 0;
  protected orderSide: 'Buy' | 'Sell' = 'Buy';
  protected orderMessage = '';
  protected orderError = false;
  protected isSubmitting = false;
  protected modalState: 'closed' | 'processing' | 'submitted' | 'error' = 'closed';

  ngOnInit(): void {
    this.holdingsService.getInstruments().subscribe({
      next: (instruments) => {
        this.instruments = instruments;
        this.cdr.markForCheck();
      },
      error: () => {
        this.instrumentsError = 'Instruments could not be loaded. Please try again later.';
        this.cdr.markForCheck();
      },
    });
    this.loadCustomer();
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
    this.searchResults = query
      ? this.instruments.filter((i) =>
          i.symbol.toLowerCase().includes(query) || i.assetClass.toLowerCase().includes(query),
        )
      : this.instruments;
  }

  protected selectStock(stock: Instrument): void {
    this.selectedStock = stock;
    this.searchTerm = stock.symbol;
    this.searchResults = [];
    this.searchPerformed = false;
    this.orderMessage = '';
  }

  protected setOrderSide(side: 'Buy' | 'Sell'): void {
    this.orderSide = side;
    this.orderMessage = '';
  }

  protected get estimatedTotal(): number {
    return Math.max(0, Number(this.quantity) || 0) * Math.max(0, Number(this.orderPrice) || 0);
  }

  protected submitOrder(): void {
    const quantity = Number(this.quantity);
    const price = Number(this.orderPrice);
    if (!this.selectedStock || !this.customer || !Number.isInteger(quantity) || quantity < 1 || price <= 0) {
      this.setMessage('Choose an instrument and enter a whole-number quantity and a valid price.', true);
      return;
    }

    const side = this.orderSide === 'Buy' ? 'BUY' : 'SELL';
    const symbol = this.selectedStock.symbol;
    this.isSubmitting = true;
    this.modalState = 'processing';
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
          this.modalState = 'error';
          this.setMessage('Order was not completed. Please check your order history.', true);
          this.loadCustomer();
          return;
        }
        this.modalState = 'submitted';
        this.setMessage(`${this.orderSide} order accepted: ${quantity} ${symbol} at $${price.toFixed(2)} each.`, false);
        this.loadCustomer();
      },
      error: (err) => {
        this.isSubmitting = false;
        this.modalState = 'error';
        const detail = err?.error?.message ?? err?.error?.error;
        this.setMessage(`Order rejected${detail ? `: ${detail}` : '. Please check your cash or holdings and try again.'}`, true);
        this.loadCustomer();
      },
    });
  }

  protected closeModal(): void {
    this.modalState = 'closed';
  }

  protected goToOrderHistory(): void {
    this.modalState = 'closed';
    this.router.navigateByUrl('/order-history');
  }

  private loadCustomer(): void {
    const email = this.auth.userEmail;
    if (!email) {
      return;
    }
    this.holdingsService.getCustomerByEmail(email).subscribe({
      next: (customer) => {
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
      },
    });
  }

  private setMessage(message: string, isError: boolean): void {
    this.orderMessage = message;
    this.orderError = isError;
    this.cdr.markForCheck();
  }
}
