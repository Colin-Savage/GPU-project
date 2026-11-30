import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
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

  ngOnInit(): void {
    this.holdingsService.getInstruments().subscribe({
      next: (instruments) => (this.instruments = instruments),
      error: () => (this.instrumentsError = 'Instruments could not be loaded. Please try again later.'),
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
    this.holdingsService.placeOrder(side, {
      userId: this.customer.clientId,
      instrumentId: this.selectedStock.instrumentId,
      side,
      quantity,
      price,
    }).subscribe({
      next: () => {
        this.isSubmitting = false;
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
    const email = this.auth.userEmail;
    if (!email) {
      return;
    }
    this.holdingsService.getCustomerByEmail(email).subscribe({
      next: (customer) => {
        this.customer = customer;
        this.holdingsService.getHoldings(customer.clientId).subscribe({
          next: (holdings) => (this.holdings = holdings),
          error: () => (this.holdings = []),
        });
      },
    });
  }

  private setMessage(message: string, isError: boolean): void {
    this.orderMessage = message;
    this.orderError = isError;
  }
}
