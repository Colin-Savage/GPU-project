import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { AccountChip } from './account-chip';

describe('AccountChip', () => {
	beforeEach(async () => {
		const payload = btoa(JSON.stringify({ firstName: 'Ada', lastName: 'Lovelace' }));
		sessionStorage.setItem('northstar.jwt', `header.${payload}.signature`);

		await TestBed.configureTestingModule({
			imports: [AccountChip],
			providers: [provideHttpClient()],
		}).compileComponents();
	});

	afterEach(() => sessionStorage.clear());

	it('shows the signed-in user name and initials from the token', () => {
		const fixture = TestBed.createComponent(AccountChip);
		fixture.detectChanges();

		expect(fixture.nativeElement.textContent).toContain('Ada Lovelace');
		expect(fixture.nativeElement.querySelector('.avatar')?.textContent.trim()).toBe('AL');
	});
});