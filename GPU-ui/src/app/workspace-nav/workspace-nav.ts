import { Component } from '@angular/core';
import { ActivatedRoute, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { SessionTimeoutService } from '../services/session-timeout.service';
import { DevCashService } from '../services/dev-cash.service';

@Component({
  imports: [RouterLink, RouterLinkActive],
  selector: 'app-workspace-nav',
  styleUrl: './workspace-nav.css',
  templateUrl: './workspace-nav.html',
})
export class WorkspaceNav {
  readonly supportMode: boolean;
  readonly supportParams: Record<string, string> | null;

  constructor(
    protected readonly timeout: SessionTimeoutService,
    protected readonly devCash: DevCashService,
    route: ActivatedRoute,
    auth: AuthService,
  ) {
    const params = route.snapshot.queryParamMap;
    const userId = params.get('supportUserId');
    this.supportMode = auth.userRole === 'SUPPORT' && !!userId && Number(userId) > 0;
    this.supportParams = this.supportMode ? {
      supportUserId: userId!,
      supportFirstName: params.get('supportFirstName') ?? '',
      supportLastName: params.get('supportLastName') ?? '',
    } : null;
  }
}
