import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthenticationService } from '../authentication-service';

/** Signed-in users only; otherwise go to Sign In and come back afterwards. */
export const signedInGuard: CanActivateFn = (_route, state) =>
  inject(AuthenticationService).isSignedIn() ||
  inject(Router).createUrlTree(['/sign-in'], { queryParams: { returnUrl: state.url } });

/** Visitors only (Sign In, Register): a signed-in user goes to Browse Hikes. */
export const visitorGuard: CanActivateFn = () =>
  !inject(AuthenticationService).isSignedIn() || inject(Router).createUrlTree(['/hikes']);