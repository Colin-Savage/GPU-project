import { Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { NavigationEnd, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { randomGooseTip } from './goose-tips.data';

@Component({
  selector: 'app-goose-tips',
  templateUrl: './goose-tips.html',
  styleUrl: './goose-tips.css',
})
export class GooseTips {
  private readonly auth = inject(AuthService);
  protected readonly visible = signal(false);
  protected readonly tip = signal<string | null>(null);
  private readonly fab = viewChild<ElementRef<HTMLButtonElement>>('fab');

  constructor() {
    inject(Router).events.subscribe((event) => {
      if (event instanceof NavigationEnd) {
        const isClient = this.auth.userRole === 'CUSTOMER';
        this.visible.set(isClient);
        if (!isClient) {
          this.tip.set(null);
        }
      }
    });
  }

  protected showTip(): void {
    this.tip.set(randomGooseTip());
  }

  protected close(): void {
    const hadFocusInside = this.tip() !== null && !!document.activeElement?.closest('.goose-bubble');
    this.tip.set(null);
    if (hadFocusInside) {
      this.fab()?.nativeElement.focus();
    }
  }
}
