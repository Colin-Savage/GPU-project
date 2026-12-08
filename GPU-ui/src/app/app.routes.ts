import { Routes } from '@angular/router';
import { CommercialPage } from './commercial-page/commercial-page';
import { CompliancePage } from './compliance-page/compliance-page';
import { SupportPage } from './support-page/support-page';
import { Dashboard } from './dashboard/dashboard';
import { LoginPage } from './login-page/login-page';
import { OrderHistoryPage } from './order-history-page/order-history-page';
import { RegisterPage } from './register-page/register-page';
import { TradingPage } from './trading-page/trading-page';
import { GlossaryPage } from './glossary-page/glossary-page';
import { ResetPass } from './reset-pass/reset-pass';
import { authGuard, roleGuard, workspaceLandingGuard } from './auth/auth.guard';

export const routes: Routes = [
	{ path: '', redirectTo: 'login', pathMatch: 'full' },
	{ path: 'login', component: LoginPage, title: 'Log in | GOLDEN GOO$E' },
	{ path: 'reset-pass', component: ResetPass, title: 'Reset password | GOLDEN GOO$E' },
	{ path: 'register', component: RegisterPage, title: 'Create account | GOLDEN GOO$E' },
	{ path: 'dashboard', component: Dashboard, canActivate: [workspaceLandingGuard], title: 'Dashboard | GOLDEN GOO$E' },
	{ path: 'support', component: SupportPage, canActivate: [roleGuard], data: { role: 'SUPPORT' }, title: 'Support | GOLDEN GOO$E' },
	{ path: 'compliance', component: CompliancePage, canActivate: [roleGuard], data: { role: 'COMPLIANCE' }, title: 'Compliance | GOLDEN GOO$E' },
	{ path: 'commercial', component: CommercialPage, canActivate: [roleGuard], data: { role: 'COMMERCIAL' }, title: 'Commercial | GOLDEN GOO$E' },
	{ path: 'trade', component: TradingPage, canActivate: [workspaceLandingGuard], title: 'Trade | GOLDEN GOO$E' },
	{ path: 'order-history', component: OrderHistoryPage, canActivate: [workspaceLandingGuard], title: 'Order history | GOLDEN GOO$E' },
	{ path: 'glossary', component: GlossaryPage, canActivate: [workspaceLandingGuard], title: 'Trading glossary | GOLDEN GOO$E' },
	{ path: '**', redirectTo: 'login' },
];
