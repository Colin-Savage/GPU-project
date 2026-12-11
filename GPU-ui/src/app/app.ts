import { Component, ElementRef, effect, signal, viewChild } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { SessionTimeoutService } from './services/session-timeout.service';
import { GooseTips } from './goose-tips/goose-tips';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, GooseTips],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  protected readonly title = signal('GPU-ui');
  private readonly stillHere = viewChild<ElementRef<HTMLButtonElement>>('stillHere');
  private previousFocus: HTMLElement | null = null;

  constructor(protected readonly timeout: SessionTimeoutService) {
    effect(() => {
      const button = this.stillHere()?.nativeElement;
      if (button) {
        this.previousFocus = document.activeElement as HTMLElement | null;
        button.focus();
      } else {
        this.previousFocus?.focus();
        this.previousFocus = null;
      }
    });
  }

  // Keep Tab/Shift+Tab inside the modal dialog.
  protected trapFocus(event: KeyboardEvent): void {
    if (event.key !== 'Tab') {
      return;
    }
    const buttons = Array.from(
      (event.currentTarget as HTMLElement).querySelectorAll<HTMLButtonElement>('button'),
    );
    const first = buttons[0];
    const last = buttons[buttons.length - 1];
    if (event.shiftKey && document.activeElement === first) {
      event.preventDefault();
      last.focus();
    } else if (!event.shiftKey && document.activeElement === last) {
      event.preventDefault();
      first.focus();
    }
  }
}
