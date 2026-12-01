import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  selector: 'app-commercial-page',
  template: `
    <main>
      <h1>Commercial</h1>
      <p>Welcome to the Commercial workspace.</p>
      <a routerLink="/dashboard">Back to dashboard</a>
    </main>
  `,
})
export class CommercialPage {}
