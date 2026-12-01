import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';
import { routes } from './app.routes';
import { LoginPage } from './login-page/login-page';
import { authGuard, roleGuard } from './auth/auth.guard';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter(routes)],
    }).compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('should route the root path to the login page', () => {
    expect(routes[0]).toMatchObject({ path: '', redirectTo: 'login', pathMatch: 'full' });
    expect(routes.find((route) => route.path === 'login')?.component).toBe(LoginPage);
  });

  it('should keep login and registration public and protect the main pages', () => {
    for (const path of ['login', 'register']) {
      expect(routes.find((route) => route.path === path)?.canActivate).toBeUndefined();
    }

    for (const path of ['dashboard', 'trade', 'order-history']) {
      expect(routes.find((route) => route.path === path)?.canActivate).toContain(authGuard);
    }
  });

  it('should expose role-protected admin pages for support, compliance, and commercial', () => {
    expect(routes.find((route) => route.path === 'admin/support')).toMatchObject({
      canActivate: [roleGuard],
      data: { role: 'SUPPORT' },
    });
    expect(routes.find((route) => route.path === 'admin/complaince')).toMatchObject({
      canActivate: [roleGuard],
      data: { role: 'COMPLIANCE' },
    });
    expect(routes.find((route) => route.path === 'admin/commerical')).toMatchObject({
      canActivate: [roleGuard],
      data: { role: 'COMMERCIAL' },
    });
  });
});
