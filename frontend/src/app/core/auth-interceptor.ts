
import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthenticationService } from '../authentication-service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthenticationService);
  const authHeader = auth.getAuthorizationHeaders().get('Authorization');

  // Attach Basic auth header to internal API requests if signed in and not already set
  if (authHeader && req.url.startsWith('/api') && !req.headers.has('Authorization')) {
    req = req.clone({
      setHeaders: { Authorization: authHeader },
    });
  }

  return next(req);
};