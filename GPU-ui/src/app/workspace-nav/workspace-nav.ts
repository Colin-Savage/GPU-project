import { Component, Input } from '@angular/core';
import { ActivatedRoute, RouterLink, RouterLinkActive } from '@angular/router';
import { AccountChip } from '../account-chip/account-chip';
import { AuthService } from '../services/auth.service';
import { SessionTimeoutService } from '../services/session-timeout.service';
import { DevCashService } from '../services/dev-cash.service';
import { EndDayService } from '../services/end-day.service';

@Component({
  imports: [RouterLink, RouterLinkActive, AccountChip],
  selector: 'app-workspace-nav',
  styleUrl: './workspace-nav.css',
  templateUrl: './workspace-nav.html',
})
export class WorkspaceNav {
  @Input() hideHistory = false;
  menuOpen = false;
  devToolsOpen = false;
  readonly supportMode: boolean;
  readonly supportParams: Record<string, string> | null;
  readonly accountSearchPath: string;
  readonly accountSearchLabel: string;
  readonly isComplianceUser: boolean;
  readonly showDevTools: boolean;

  constructor(
    protected readonly timeout: SessionTimeoutService,
    protected readonly devCash: DevCashService,
    protected readonly endDay: EndDayService,
    route: ActivatedRoute,
    auth: AuthService,
  ) {
    this.isComplianceUser = auth.userRole === 'COMPLIANCE';
    this.showDevTools = auth.userRole !== 'SUPPORT' && auth.userRole !== 'COMPLIANCE';
    const params = route.snapshot.queryParamMap;
    const userId = params.get('supportUserId');
    this.supportMode = (auth.userRole === 'SUPPORT' || auth.userRole === 'COMPLIANCE') && !!userId && Number(userId) > 0;
    this.accountSearchPath = this.isComplianceUser ? '/compliance' : '/support';
    this.accountSearchLabel = this.isComplianceUser ? 'Compliance Search' : 'Support Search';
    this.supportParams = this.supportMode ? {
      supportUserId: userId!,
      supportFirstName: params.get('supportFirstName') ?? '',
      supportLastName: params.get('supportLastName') ?? '',
    } : null;
  }
}
