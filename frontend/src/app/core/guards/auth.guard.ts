import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.isAuthenticated()) {
    return true;
  }
  return router.createUrlTree(['/login']);
};

export const guestGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.isAuthenticated()) {
    return router.createUrlTree(['/app/dashboard']);
  }
  return true;
};

export const permissionGuard = (requiredPermissions: string[], superAdminOnly = false): CanActivateFn => {
  return () => {
    const auth = inject(AuthService);
    const router = inject(Router);
    if (!auth.isAuthenticated()) {
      return router.createUrlTree(['/login']);
    }
    if (auth.isSuperAdmin()) {
      return true;
    }
    if (superAdminOnly) {
      return router.createUrlTree(['/app/dashboard']);
    }
    if (requiredPermissions.length === 0 || auth.hasAnyPermission(requiredPermissions)) {
      return true;
    }
    return router.createUrlTree(['/app/dashboard']);
  };
};
