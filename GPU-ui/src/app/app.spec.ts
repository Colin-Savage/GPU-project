import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';
import { routes } from './app.routes';
import { LoginPage } from './login-page/login-page';
import { roleGuard, workspaceLandingGuard } from './auth/auth.guard';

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
      expect(routes.find((route) => route.path === path)?.canActivate).toContain(workspaceLandingGuard);
    }
  });

  it('uses the workspace landing guard for bare customer workspace routes while retaining contextual support navigation', () => {
    for (const path of ['dashboard', 'trade', 'order-history']) {
      expect(routes.find((route) => route.path === path)?.canActivate).toEqual([workspaceLandingGuard]);
    }
  });

  it('should expose role-protected   pages for support, compliance, and commercial', () => {
      expect(routes.find((route) => route.path === 'support')).toMatchObject({
      canActivate: [roleGuard],
      data: { role: 'SUPPORT' },
    });
    expect(routes.find((route) => route.path === 'compliance')).toMatchObject({
      canActivate: [roleGuard],
      data: { role: 'COMPLIANCE' },
    });
    expect(routes.find((route) => route.path === 'commercial')).toMatchObject({
      canActivate: [roleGuard],
      data: { role: 'COMMERCIAL' },
    });
  });
});
