import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AccountChip } from '../account-chip/account-chip';

@Component({
  imports: [RouterLink, AccountChip],
  selector: 'app-dashboard',
  styleUrl: './dashboard.css',
  templateUrl: './dashboard.html',
})
export class Dashboard {
  readonly currentDate = new Intl.DateTimeFormat('en-US', {
    weekday: 'long',
    month: 'long',
    day: 'numeric',
    year: 'numeric',
  }).format(new Date()).toUpperCase();
}
