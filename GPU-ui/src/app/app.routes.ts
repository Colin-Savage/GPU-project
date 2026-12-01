import { Routes } from '@angular/router';
import { AdminPage } from './admin-page/admin-page';
import { Dashboard } from './dashboard/dashboard';
import { LoginPage } from './login-page/login-page';
import { OrderHistoryPage } from './order-history-page/order-history-page';
import { RegisterPage } from './register-page/register-page';
import { TradingPage } from './trading-page/trading-page';
import { authGuard, roleGuard } from './auth/auth.guard';

export const routes: Routes = [
	{ path: '', redirectTo: 'login', pathMatch: 'full' },
	{ path: 'login', component: LoginPage, title: 'Log in | GOLDEN GOO$E' },
	{ path: 'register', component: RegisterPage, title: 'Create account | GOLDEN GOO$E' },
	{ path: 'dashboard', component: Dashboard, canActivate: [authGuard], title: 'Dashboard | GOLDEN GOO$E' },
	{ path: 'admin/support', component: AdminPage, canActivate: [roleGuard], data: { role: 'SUPPORT' }, title: 'Support | GOLDEN GOO$E' },
	{ path: 'admin/complaince', component: AdminPage, canActivate: [roleGuard], data: { role: 'COMPLIANCE' }, title: 'Compliance | GOLDEN GOO$E' },
	{ path: 'admin/commerical', component: AdminPage, canActivate: [roleGuard], data: { role: 'COMMERCIAL' }, title: 'Commercial | GOLDEN GOO$E' },
	{ path: 'trade', component: TradingPage, canActivate: [authGuard], title: 'Trade | GOLDEN GOO$E' },
	{ path: 'order-history', component: OrderHistoryPage, canActivate: [authGuard], title: 'Order history | GOLDEN GOO$E' },
	{ path: '**', redirectTo: 'login' },
];
