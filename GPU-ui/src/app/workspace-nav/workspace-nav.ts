import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

@Component({
  imports: [RouterLink, RouterLinkActive],
  selector: 'app-workspace-nav',
  styleUrl: './workspace-nav.css',
  templateUrl: './workspace-nav.html',
})
export class WorkspaceNav {}
