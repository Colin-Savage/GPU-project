import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AccountChip } from '../account-chip/account-chip';
import { WorkspaceNav } from '../workspace-nav/workspace-nav';
import { SupportCustomer, SupportCustomerService } from '../services/support-customer.service';

@Component({
  imports: [FormsModule, RouterLink, AccountChip, WorkspaceNav],
  selector: 'app-support-page',
  styleUrl: './support-page.css',
  templateUrl: './support-page.html',
})
export class SupportPage {
  private readonly cdr = inject(ChangeDetectorRef);
  protected searchTerm = '';
  protected users: SupportCustomer[] = [];
  protected hasSearched = false;
  protected isLoading = false;
  protected errorMessage = '';
  private searchSequence = 0;

  constructor(private readonly supportCustomerService: SupportCustomerService) {}

  protected searchUsers(): void {
    const query = this.searchTerm.trim();
    this.searchSequence++;
    const sequence = this.searchSequence;
    this.users = [];
    this.errorMessage = '';

    if (!query) {
      this.hasSearched = false;
      this.isLoading = false;
      return;
    }

    this.hasSearched = true;
    this.isLoading = true;
    this.supportCustomerService.search(query).subscribe({
      next: (users) => {
        if (sequence !== this.searchSequence) return;
        this.users = users;
        this.isLoading = false;
        this.cdr.markForCheck();
      },
      error: () => {
        if (sequence !== this.searchSequence) return;
        this.errorMessage = 'Could not search user accounts. Please try again.';
        this.isLoading = false;
        this.cdr.markForCheck();
      },
    });
  }
}
