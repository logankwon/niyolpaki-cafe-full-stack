import { inject } from '@angular/core';
import { CanActivateFn, CanMatchFn, Router } from '@angular/router';
import { map } from 'rxjs';
import { SessionService } from './services/session.service';

const STAFF_PREFIXES = new Set(['starter', 'inventario', 'insumos', 'carta', 'recetas', 'pedidos', 'finanzas', 'personal']);

export const staffMatch: CanMatchFn = (_route, segments) =>
  segments.length > 0 && STAFF_PREFIXES.has(segments[0].path);

export const authGuard: CanActivateFn = () => {
  const session = inject(SessionService);
  const router = inject(Router);
  return session.ensure().pipe(map((profile) => (profile ? true : router.createUrlTree(['/authentication/login']))));
};

export const moduleGuard: CanActivateFn = (route) => {
  const session = inject(SessionService);
  const router = inject(Router);
  const moduleName = route.data['module'] as string | undefined;
  return session.ensure().pipe(
    map((profile) => {
      if (!profile) {
        return router.createUrlTree(['/authentication/login']);
      }
      const allowed = (profile.modules ?? []).includes(moduleName ?? '');
      return !moduleName || allowed ? true : router.createUrlTree(['/starter']);
    }),
  );
};
