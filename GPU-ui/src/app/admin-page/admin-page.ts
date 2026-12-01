import { Component } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  selector: 'app-admin-page',
  template: `
    <main>
      <h1>{{ section }} administration</h1>
      <p>Welcome to the {{ section }} workspace.</p>
      <a routerLink="/dashboard">Back to dashboard</a>
    </main>
  `,
})
export class AdminPage {
  section = '';

  constructor(route: ActivatedRoute) {
    route.data.subscribe(({ role }) => {
      this.section = role === 'SUPPORT'
        ? 'Support'
        : role === 'COMPLIANCE'
          ? 'Compliance'
          : 'Commercial';
    });
  }
}
