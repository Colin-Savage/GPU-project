import { Routes } from '@angular/router';
import { Dashboard } from './dashboard/dashboard';
import { LandingPage } from './landing-page/landing-page';
import { LoginPage } from './login-page/login-page';
import { OrderHistoryPage } from './order-history-page/order-history-page';
import { RegisterPage } from './register-page/register-page';
import { TradingPage } from './trading-page/trading-page';
import { authGuard } from './auth/auth.guard';

export const routes: Routes = [
	{ path: '', component: LandingPage, title: 'Welcome | Northstar' },
	{ path: 'login', component: LoginPage, title: 'Log in | Northstar' },
	{ path: 'register', component: RegisterPage, title: 'Create account | Northstar' },
	{ path: 'dashboard', component: Dashboard, canActivate: [authGuard], title: 'Dashboard | Northstar' },
	{ path: 'trade', component: TradingPage, canActivate: [authGuard], title: 'Trade | Northstar' },
	{ path: 'order-history', component: OrderHistoryPage, canActivate: [authGuard], title: 'Order history | Northstar' },
	{ path: '**', redirectTo: '' },
];
