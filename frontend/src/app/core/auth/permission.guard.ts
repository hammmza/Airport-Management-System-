import { inject } from '@angular/core';
import {
  ActivatedRouteSnapshot,
  CanActivateFn,
  Router,
  RouterStateSnapshot,
} from '@angular/router';

import { ToastService } from '../services/toast.service';
import { Permission } from './auth.model';
import { AuthService } from './auth.service';

/**
 * Protects a module's pages. The route says which permission it needs:
 *
 *   { path: 'operations', canActivate: [permissionGuard], data: { permission: 'VOLS_LIRE' }, ... }
 *
 * - not logged in       -> login page, then back to the requested page;
 * - missing permission  -> message and dashboard.
 *
 * This only improves the user experience: the backend checks the same permission
 * on every request (SecurityConfig.MODULE_RULES).
 */
export const permissionGuard: CanActivateFn = (
  route: ActivatedRouteSnapshot,
  state: RouterStateSnapshot,
) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const permission = route.data['permission'] as Permission | undefined;

  if (!auth.token()) {
    return router.createUrlTree(['/connexion'], { queryParams: { retour: state.url } });
  }
  if (permission && !auth.hasPermission(permission)) {
    inject(ToastService).error("Vous n'avez pas la permission d'ouvrir cette page.");
    return router.createUrlTree(['/staff']);
  }
  return true;
};
