import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  return auth.token ? true : router.createUrlTree(['/login']);
};

export const workspaceLandingGuard: CanActivateFn = (route) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (!auth.token) {
    return router.createUrlTree(['/login']);
  }

  const supportUserId = Number(route.queryParamMap.get('supportUserId'));
  const hasCustomerContext = Number.isInteger(supportUserId) && supportUserId > 0;
  if (hasCustomerContext) {
    return true;
  }

  if (auth.userRole === 'SUPPORT') {
    return router.createUrlTree(['/support']);
  }
  if (auth.userRole === 'COMPLIANCE') {
    return router.createUrlTree(['/compliance']);
  }
  return true;
};

export const roleGuard: CanActivateFn = (route) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (!auth.token) {
    return router.createUrlTree(['/login']);
  }

  return auth.userRole === route.data['role']
    ? true
    : router.createUrlTree(['/dashboard']);
};
