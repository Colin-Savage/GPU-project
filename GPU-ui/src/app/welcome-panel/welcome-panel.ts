import { Component, Input } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
	imports: [RouterLink],
	selector: 'app-welcome-panel',
	styleUrl: './welcome-panel.css',
	templateUrl: './welcome-panel.html',
})
export class WelcomePanel {
	@Input({ required: true }) mode!: 'login' | 'register';
}