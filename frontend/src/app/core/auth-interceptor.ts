import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from './auth-service';

/** Adds the HTTP Basic header to every /api call when the user is signed in. */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const header = inject(AuthService).authorizationHeader();
  if (!header || !req.url.startsWith('/api')) return next(req);
  return next(req.clone({ setHeaders: { Authorization: header } }));
};