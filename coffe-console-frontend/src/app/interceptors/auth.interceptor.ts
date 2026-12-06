import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Observable, catchError, finalize, shareReplay, switchMap, throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import { LoginEngineService } from '../services/login-engine.service';
import { SessionService } from '../services/session.service';

const RETRY_HEADER = 'X-Session-Retry';
let refreshInFlight: Observable<boolean> | null = null;

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const session = inject(SessionService);
  const login = inject(LoginEngineService);
  const isApi = req.url.startsWith(environment.baseUrl);
  const outgoing = isApi ? req.clone({ withCredentials: true }) : req;

  return next(outgoing).pipe(
    catchError((error: unknown) => {
      const skip =
        !isApi ||
        req.url.includes('/auth/login') ||
        req.url.includes('/auth/refresh') ||
        req.url.includes('/auth/logout') ||
        req.headers.has(RETRY_HEADER) ||
        !(error instanceof HttpErrorResponse) ||
        error.status !== 401;
      if (skip) {
        return throwError(() => error);
      }
      return refreshSession(login).pipe(
        switchMap((refreshed) => {
          if (!refreshed) {
            session.signOut();
            return throwError(() => error);
          }
          return next(req.clone({ withCredentials: true, setHeaders: { [RETRY_HEADER]: '1' } }));
        }),
      );
    }),
  );
};

function refreshSession(login: LoginEngineService): Observable<boolean> {
  if (!refreshInFlight) {
    refreshInFlight = login.refresh().pipe(
      finalize(() => {
        refreshInFlight = null;
      }),
      shareReplay({ bufferSize: 1, refCount: false }),
    );
  }
  return refreshInFlight;
}
