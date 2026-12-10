import { Component } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AccountChip } from '../account-chip/account-chip';
import { AuthService } from '../services/auth.service';
import { WorkspaceNav } from '../workspace-nav/workspace-nav';

@Component({
  imports: [RouterLink, AccountChip, WorkspaceNav],
  selector: 'app-glossary-page',
  styleUrl: './glossary-page.css',
  templateUrl: './glossary-page.html',
})
export class GlossaryPage {
  constructor(private readonly auth: AuthService, private readonly router: Router) {}

  get isComplianceUser(): boolean {
    return this.auth.userRole === 'COMPLIANCE';
  }

  get isStaffUser(): boolean {
    return this.auth.userRole === 'COMPLIANCE' || this.auth.userRole === 'SUPPORT';
  }

  get customerSearchPath(): string {
    return this.isComplianceUser ? '/compliance' : '/support';
  }

  get brandHomePath(): string {
    return this.auth.userRole === 'SUPPORT' ? '/support' : this.auth.userRole === 'COMPLIANCE' ? '/compliance' : '/dashboard';
  }

  logout(): void {
    this.auth.logout();
    void this.router.navigateByUrl('/login');
  }

  readonly terms = [
    { term: 'Audit trail', definition: 'A permanent record of an order and the decisions and updates made during its life.' },
    { term: 'Cash balance', definition: 'The cash currently available in your account. Buying and selling can change this balance.' },
    { term: 'Crypto asset', definition: 'A digital asset that can be traded on a supported crypto market.' },
    { term: 'Equity', definition: 'A share that represents partial ownership in a company.' },
    { term: 'Execution', definition: 'The process of completing an accepted buy or sell order using a market price.' },
    { term: 'Fill', definition: 'The result of an order being executed, updating your holdings and cash.' },
    { term: 'Foreign exchange (FX)', definition: 'The trading of one currency for another, usually shown as a currency pair.' },
    { term: 'Holding', definition: 'An instrument and quantity that you currently own in your account.' },
    { term: 'Instrument', definition: 'A tradable asset, such as a company share, currency pair, or crypto asset.' },
    { term: 'Market quote', definition: 'A recent market price for an instrument. It can change as market conditions change.' },
    { term: 'Order', definition: 'Your instruction to buy or sell a specific quantity of an instrument.' },
    { term: 'Order status', definition: 'The current stage of an order: submitted, accepted, filled, or rejected.' },
    { term: 'Portfolio', definition: 'The collection of your cash balance and holdings.' },
    { term: 'Position', definition: 'Your current holding in a particular instrument.' },
    { term: 'Ticker', definition: 'A short code used to identify an instrument, for example AAPL for Apple Inc.' },
  ];
}
