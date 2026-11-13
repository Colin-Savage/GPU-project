import { Routes } from '@angular/router';
import { Dashboard } from './dashboard/dashboard';
import { LandingPage } from './landing-page/landing-page';
import { LoginPage } from './login-page/login-page';
import { OrderHistoryPage } from './order-history-page/order-history-page';
import { RegisterPage } from './register-page/register-page';
import { TradingPage } from './trading-page/trading-page';

export const routes: Routes = [
	{ path: '', component: LandingPage, title: 'Welcome | Northstar' },
	{ path: 'login', component: LoginPage, title: 'Log in | Northstar' },
	{ path: 'register', component: RegisterPage, title: 'Create account | Northstar' },
	{ path: 'dashboard', component: Dashboard, title: 'Dashboard | Northstar' },
	{ path: 'trade', component: TradingPage, title: 'Trade | Northstar' },
	{ path: 'order-history', component: OrderHistoryPage, title: 'Order history | Northstar' },
	{ path: '**', redirectTo: '' },
];
