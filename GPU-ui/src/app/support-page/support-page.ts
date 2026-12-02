import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AccountChip } from '../account-chip/account-chip';
import { WorkspaceNav } from '../workspace-nav/workspace-nav';

interface SupportUser {
  firstName: string;
  lastName: string;
  email: string;
  status: 'ACTIVE' | 'SUSPENDED' | 'CLOSED' | 'PENDING';
}

@Component({
  imports: [FormsModule, RouterLink, AccountChip, WorkspaceNav],
  selector: 'app-support-page',
  styleUrl: './support-page.css',
  templateUrl: './support-page.html',
})
export class SupportPage {
  protected searchTerm = '';
  protected submittedSearch = '';

  // Temporary UI data until the support user-search endpoint is connected.
  protected readonly users: SupportUser[] = [
    { firstName: 'Alex', lastName: 'Morgan', email: 'alex.morgan@example.com', status: 'ACTIVE' },
    { firstName: 'Jordan', lastName: 'Lee', email: 'jordan.lee@example.com', status: 'SUSPENDED' },
    { firstName: 'Taylor', lastName: 'Chen', email: 'taylor.chen@example.com', status: 'PENDING' },
    { firstName: 'Casey', lastName: 'Rivera', email: 'casey.rivera@example.com', status: 'CLOSED' },
  ];

  protected get filteredUsers(): SupportUser[] {
    const query = this.submittedSearch.trim().toLowerCase();
    return query ? this.users.filter((user) => `${user.firstName} ${user.lastName} ${user.email}`.toLowerCase().includes(query)) : this.users;
  }

  protected searchUsers(): void {
    this.submittedSearch = this.searchTerm;
  }
}
