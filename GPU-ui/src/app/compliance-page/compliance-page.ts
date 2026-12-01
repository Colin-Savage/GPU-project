import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  selector: 'app-compliance-page',
  template: `
    <main>
      <h1>Compliance</h1>
      <p>Welcome to the Compliance workspace.</p>
      <a routerLink="/dashboard">Back to dashboard</a>
    </main>
  `,
})
export class CompliancePage {}
