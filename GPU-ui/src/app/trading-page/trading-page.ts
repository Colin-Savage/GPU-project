import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AccountChip } from '../account-chip/account-chip';
import { WorkspaceNav } from '../workspace-nav/workspace-nav';

interface Stock {
  symbol: string;
  name: string;
  price: number;
  change: string;
  tone: string;
}

@Component({
  imports: [FormsModule, RouterLink, AccountChip, WorkspaceNav],
  selector: 'app-trading-page',
  styleUrl: './trading-page.css',
  templateUrl: './trading-page.html',
})
export class TradingPage {
  protected readonly stocks: Stock[] = [
    { symbol: 'AAPL', name: 'Apple Inc.', price: 178.90, change: '+1.42%', tone: 'apple' },
    { symbol: 'NVDA', name: 'NVIDIA Corporation', price: 141.08, change: '+2.81%', tone: 'nvidia' },
    { symbol: 'MSFT', name: 'Microsoft Corporation', price: 421.05, change: '+0.64%', tone: 'microsoft' },
    { symbol: 'TSLA', name: 'Tesla, Inc.', price: 338.22, change: '-0.37%', tone: 'tesla' },
    { symbol: 'AMZN', name: 'Amazon.com, Inc.', price: 214.15, change: '+0.92%', tone: 'amazon' },
  ];
  protected searchTerm = '';
  protected searchPerformed = false;
  protected searchResults: Stock[] = [];
  protected selectedStock: Stock | null = null;
  protected quantity = 1;
  protected orderPrice = 0;
  protected orderSide: 'Buy' | 'Sell' = 'Buy';
  protected orderMessage = '';

  protected searchStocks(): void {
    const query = this.searchTerm.trim().toLowerCase();
    this.searchPerformed = true;
    this.selectedStock = null;
    this.orderPrice = 0;
    this.orderMessage = '';
    this.searchResults = query
      ? this.stocks.filter((stock) =>
          stock.symbol.toLowerCase().includes(query) || stock.name.toLowerCase().includes(query),
        )
      : this.stocks;
  }

  protected selectStock(stock: Stock): void {
    this.selectedStock = stock;
    this.searchTerm = `${stock.symbol} — ${stock.name}`;
    this.searchResults = [];
    this.searchPerformed = false;
    this.orderPrice = stock.price;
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
    if (!this.selectedStock || Number(this.quantity) < 1 || Number(this.orderPrice) <= 0) {
      this.orderMessage = 'Choose a stock and enter a valid quantity and price to preview this order.';
      return;
    }

    this.orderMessage = `Demo ${this.orderSide.toLowerCase()} preview: ${this.quantity} ${this.selectedStock.symbol} share${Number(this.quantity) === 1 ? '' : 's'} at $${Number(this.orderPrice).toFixed(2)} each — $${this.estimatedTotal.toFixed(2)} total. No real order was placed.`;
  }
}
