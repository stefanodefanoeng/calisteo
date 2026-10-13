import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, from, switchMap, throwError } from 'rxjs';
import { Auth } from './auth';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  if (!request.url.startsWith('/api/') || request.url.startsWith('/api/auth/')) return next(request);
  const auth = inject(Auth);
  const router = inject(Router);
  const token = auth.token();
  const authenticated = token ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : request;
  return next(authenticated).pipe(catchError((error: unknown) => {
    if (!(error instanceof HttpErrorResponse) || error.status !== 401 || !token) {
      return throwError(() => error);
    }
    // Retry only after an authentication failure, never business conflicts or network failures.
    return from(auth.refresh()).pipe(switchMap(refreshed => {
      const refreshedToken = auth.token();
      if (!refreshed || !refreshedToken) {
        void router.navigateByUrl('/login');
        return throwError(() => error);
      }
      return next(request.clone({ setHeaders: { Authorization: `Bearer ${refreshedToken}` } }));
    }));
  }));
};
