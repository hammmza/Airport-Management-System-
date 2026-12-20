import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';

import { AuthService } from '../auth/auth.service';
import { API_BASE_URL } from '../config/api.config';

/**
 * Adds "Authorization: Bearer <token>" to every request sent to our API
 * when a user is logged in. Without a login, requests pass unchanged
 * (the passenger pages do not require a login).
 *
 * If the API answers 401 to a request that carried a token, the token is no longer
 * valid (expired, or the backend restarted with another key): the session is cleared,
 * so the next requests are sent without it.
 */
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  if (!request.url.startsWith(API_BASE_URL)) {
    return next(request);
  }

  const auth = inject(AuthService);
  const token = auth.token();
  // Requests are immutable: we create a modified copy with clone().
  const sent = token
    ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : request;

  return next(sent).pipe(
    catchError((error: unknown) => {
      if (token && error instanceof HttpErrorResponse && error.status === 401) {
        auth.clearSession();
      }
      return throwError(() => error);
    }),
  );
};
