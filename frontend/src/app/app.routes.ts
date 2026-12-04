import { Routes, Router } from '@angular/router';
import { Home } from './pages/home/home';
import { AuthenticationService } from './authentication-service';
import { inject } from '@angular/core';
import { Signin } from './pages/signin/signin';
import { visitorGuard } from './core/auth-guards';

export const routes: Routes = [
  { path: '', component: Home, title: 'CAR-HMS' },
   {
    path: 'hikes',
    loadComponent: () => import('./pages/browse-hikes/browse-hikes').then((m) => m.BrowseHikes),
    title: 'Browse Hikes — CAR-HMS',
  },
  {
  path: 'register',
  loadComponent: () => import('./pages/register-hiker/register-hiker').then((m) => m.RegisterHiker),
  canActivate: [() => !inject(AuthenticationService).isSignedIn() || inject(Router).createUrlTree(['/hikes'])],
  title: 'Create Account — CAR-HMS',
},
{ path: 'signin',
    canActivate: [visitorGuard],
    loadComponent: () => import('./pages/signin/signin').then((m) => m.Signin),
   title: 'Sign In' },


{
    path: 'register',
    canActivate: [visitorGuard],
    loadComponent: () => import('./pages/register-hiker/register-hiker').then((m) => m.RegisterHiker),
  },



  { path: '**', redirectTo: '' },
];


