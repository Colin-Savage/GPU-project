import { ComponentFixture, TestBed } from '@angular/core/testing';
import { LoginPage } from './login-page';
import { provideRouter, Router } from '@angular/router';
import { of } from 'rxjs';
import { vi } from 'vitest';
import { AuthService, UserRole } from '../services/auth.service';
import { PasswordResetService } from '../services/password-reset.service';

describe('LoginPage', () => {
  let component: LoginPage;
  let fixture: ComponentFixture<LoginPage>;
  let router: Router;
  let userRole: UserRole | null;

  beforeEach(async () => {
    userRole = null;
    await TestBed.configureTestingModule({
      imports: [LoginPage],
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: {
            login: () => of(undefined),
            logout: vi.fn(),
            get userRole() {
              return userRole;
            },
          },
        },
        { provide: PasswordResetService, useValue: { requestCode: () => of({ message: 'If an account exists for that email, a reset code has been sent.' }) } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(LoginPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
    router = TestBed.inject(Router);
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it.each([
    ['SUPPORT', ['/support']],
    ['COMPLIANCE', ['/compliance']],
    ['COMMERCIAL', ['/commercial']],
    ['CUSTOMER', ['/dashboard']],
  ] as const)('routes a %s user after login', (role, destination) => {
    userRole = role;
    const navigate = vi.spyOn(router, 'navigate').mockResolvedValue(true);

    component.submit();

    expect(navigate).toHaveBeenCalledWith(destination);
  });
});
