
import {  HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthenticationService } from '../authentication-service';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthenticationService);
  const authHeader = auth.getAuthorizationHeaders().get('Authorization');
  const router = inject(Router);


 // signIn() sets its own header for the credentials being tested
  const useStored = !!authHeader && req.url.startsWith('/api') && !req.headers.has('Authorization');
  const request = useStored ? req.clone({ setHeaders: { Authorization: authHeader } }) : req;

  return next(request).pipe(
    catchError((err: HttpErrorResponse) => {
      if (useStored && err.status === 401) {
        auth.signOut();
        router.navigateByUrl('/sign-in');
      }
      return throwError(() => err);
    }),
  );
};