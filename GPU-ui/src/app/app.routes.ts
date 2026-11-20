import { Routes } from '@angular/router';
import { Dashboard } from './dashboard/dashboard';
import { LoginPage } from './login-page/login-page';
import { OrderHistoryPage } from './order-history-page/order-history-page';
import { RegisterPage } from './register-page/register-page';
import { TradingPage } from './trading-page/trading-page';
import { authGuard } from './auth/auth.guard';

export const routes: Routes = [
	{ path: '', redirectTo: 'login', pathMatch: 'full' },
	{ path: 'login', component: LoginPage, title: 'Log in | GOLDEN GOO$E' },
	{ path: 'register', component: RegisterPage, title: 'Create account | GOLDEN GOO$E' },
	{ path: 'dashboard', component: Dashboard, canActivate: [authGuard], title: 'Dashboard | GOLDEN GOO$E' },
	{ path: 'trade', component: TradingPage, canActivate: [authGuard], title: 'Trade | GOLDEN GOO$E' },
	{ path: 'order-history', component: OrderHistoryPage, canActivate: [authGuard], title: 'Order history | GOLDEN GOO$E' },
	{ path: '**', redirectTo: 'login' },
];
