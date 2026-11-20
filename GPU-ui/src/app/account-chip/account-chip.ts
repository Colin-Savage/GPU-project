import { Component } from '@angular/core';
import { AuthService } from '../services/auth.service';

@Component({
	selector: 'app-account-chip',
	styleUrl: './account-chip.css',
	template: `
		<span class="account-chip" [attr.aria-label]="'Signed in as ' + displayName">
			<span class="avatar" aria-hidden="true">{{ initials }}</span>
			<span class="account-name">{{ displayName }}</span>
		</span>
	`,
})
export class AccountChip {
	readonly displayName: string;
	readonly initials: string;

	constructor(auth: AuthService) {
		const profile = auth.userProfile;
		this.displayName = profile ? `${profile.firstName} ${profile.lastName}` : 'Account';
		this.initials = profile
			? `${profile.firstName.charAt(0)}${profile.lastName.charAt(0)}`.toUpperCase()
			: '??';
	}
}