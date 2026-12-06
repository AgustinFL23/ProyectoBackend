import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService); return auth.isLoggedIn() || inject(Router).parseUrl('/login');
};
export const managerGuard: CanActivateFn = () => {
  const auth = inject(AuthService); return auth.isManager() || inject(Router).parseUrl('/');
};
