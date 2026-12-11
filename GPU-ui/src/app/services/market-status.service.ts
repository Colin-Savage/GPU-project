import { DestroyRef, Injectable, inject, signal } from '@angular/core';

const EASTERN_TIME_ZONE = 'America/New_York';
const MARKET_CHECK_INTERVAL_MS = 30_000;

@Injectable({ providedIn: 'root' })
export class MarketStatusService {
  private readonly destroyRef = inject(DestroyRef);
  readonly isOpen = signal(this.isWithinMarketHours(new Date()));

  private readonly timer = setInterval(() => {
    this.isOpen.set(this.isWithinMarketHours(new Date()));
  }, MARKET_CHECK_INTERVAL_MS);

  constructor() {
    this.destroyRef.onDestroy(() => clearInterval(this.timer));
  }

  private isWithinMarketHours(date: Date): boolean {
    const parts = new Intl.DateTimeFormat('en-US', {
      timeZone: EASTERN_TIME_ZONE,
      weekday: 'short',
      hour: '2-digit',
      minute: '2-digit',
      hourCycle: 'h23',
    }).formatToParts(date);
    const values = Object.fromEntries(parts.map(({ type, value }) => [type, value]));
    const weekday = values['weekday'];
    const minutes = Number(values['hour']) * 60 + Number(values['minute']);
    return weekday !== 'Sat' && weekday !== 'Sun' && minutes >= 570 && minutes < 960;
  }
}
