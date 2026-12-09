import { Component, Input, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../services/auth.service';

export type StaffWorkspacePage = 'dashboard' | 'trade' | 'history' | 'search';

@Component({
  imports: [RouterLink],
  selector: 'app-staff-sidebar',
  styleUrl: './staff-sidebar.css',
  templateUrl: './staff-sidebar.html',
})
export class StaffSidebar {
  @Input() supportParams: Record<string, string | number> | null = null;
  @Input() activePage: StaffWorkspacePage = 'search';

  protected menuOpen = false;
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected get homePath(): string {
    return this.auth.userRole === 'COMPLIANCE' ? '/compliance' : '/support';
  }

  protected get isSupportUser(): boolean {
    return this.auth.userRole === 'SUPPORT';
  }

  protected get userDisplayName(): string {
    const profile = this.auth.userProfile;
    return profile ? `${profile.firstName} ${profile.lastName}` : 'Account';
  }

  protected logout(): void {
    this.auth.logout();
    void this.router.navigateByUrl('/login');
  }
}
