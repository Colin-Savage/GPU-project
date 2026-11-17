import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';
import { routes } from './app.routes';
import { LandingPage } from './landing-page/landing-page';
import { authGuard } from './auth/auth.guard';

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

  it('should route the root path to the landing page', () => {
    expect(routes[0]).toMatchObject({ path: '', component: LandingPage });
  });

  it('should keep login and registration public and protect the main pages', () => {
    for (const path of ['login', 'register']) {
      expect(routes.find((route) => route.path === path)?.canActivate).toBeUndefined();
    }

    for (const path of ['dashboard', 'trade', 'order-history']) {
      expect(routes.find((route) => route.path === path)?.canActivate).toContain(authGuard);
    }
  });
});
