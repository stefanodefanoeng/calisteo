import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Auth } from './auth';
import { Role } from './models';

export const roleGuard: CanActivateFn = async route => {
  const auth = inject(Auth);
  const router = inject(Router);
  await auth.initialize();
  const user = auth.user();
  if (!user) return router.parseUrl('/login');
  const roles: readonly Role[] = route.data['roles'] ?? [];
  return roles.includes(user.ruolo) ? true : router.parseUrl('/accesso-negato');
};
