import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AccountChip } from '../account-chip/account-chip';

@Component({
  imports: [RouterLink, AccountChip],
  selector: 'app-order-history-page',
  styleUrl: './order-history-page.css',
  templateUrl: './order-history-page.html',
})
export class OrderHistoryPage {}
