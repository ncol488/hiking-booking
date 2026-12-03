import { Routes, Router } from '@angular/router';
import { Home } from './pages/home/home';
import { AuthService } from './core/auth-service';
import { inject } from '@angular/core';

export const routes: Routes = [
  { path: '', component: Home, title: 'CAR-HMS' },
   {
    path: 'hikes',
    loadComponent: () => import('./pages/browse-hikes/browse-hikes').then((m) => m.BrowseHikes),
  },
  {
  path: 'register',
  loadComponent: () => import('./pages/register-hiker/register-hiker').then((m) => m.RegisterHiker),
  canActivate: [() => !inject(AuthService).isSignedIn() || inject(Router).createUrlTree(['/hikes'])],
},
  // next: 'hikes/:id/sign-up', 'my-sign-ups', 'register', 'profile', 'admin/hikers/:id'
  { path: '**', redirectTo: '' },
  { path: '**', redirectTo: '' },

];


