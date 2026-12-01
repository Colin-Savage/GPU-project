import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  selector: 'app-support-page',
  template: `
    <main>
      <h1>Support</h1>
      <p>Welcome to the Support workspace.</p>
      <a routerLink="/dashboard">Back to dashboard</a>
    </main>
  `,
})
export class SupportPage {}
