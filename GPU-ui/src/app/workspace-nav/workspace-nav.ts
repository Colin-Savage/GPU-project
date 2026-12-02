import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { SessionTimeoutService } from '../services/session-timeout.service';
import { DevCashService } from '../services/dev-cash.service';

@Component({
  imports: [RouterLink, RouterLinkActive],
  selector: 'app-workspace-nav',
  styleUrl: './workspace-nav.css',
  templateUrl: './workspace-nav.html',
})
export class WorkspaceNav {
  constructor(
    protected readonly timeout: SessionTimeoutService,
    protected readonly devCash: DevCashService,
  ) {}
}
