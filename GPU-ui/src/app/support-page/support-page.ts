import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { SupportCustomer, SupportCustomerService } from '../services/support-customer.service';
import { AuthService } from '../services/auth.service';

@Component({
  imports: [FormsModule, RouterLink],
  selector: 'app-support-page',
  styleUrl: './support-page.css',
  templateUrl: './support-page.html',
})
export class SupportPage {
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly router = inject(Router);
  protected readonly brandHomePath: string;
  protected mobileMenuOpen = false;
  protected userDisplayName = 'Account';
  protected searchTerm = '';
  protected users: SupportCustomer[] = [];
  protected hasSearched = false;
  protected isLoading = false;
  protected errorMessage = '';
  private searchSequence = 0;

  constructor(private readonly supportCustomerService: SupportCustomerService, private readonly auth: AuthService) {
    this.brandHomePath = auth.userRole === 'COMPLIANCE' ? '/compliance' : auth.userRole === 'SUPPORT' ? '/support' : '/dashboard';
    this.userDisplayName = auth.userProfile
      ? `${auth.userProfile.firstName} ${auth.userProfile.lastName}`
      : 'Account';
  }

  protected logout(): void {
    this.auth.logout();
    void this.router.navigateByUrl('/login');
  }

  protected supportParams(user: SupportCustomer): { supportUserId: number; supportFirstName: string; supportLastName: string } {
    return { supportUserId: user.userId, supportFirstName: user.firstName, supportLastName: user.lastName };
  }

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
