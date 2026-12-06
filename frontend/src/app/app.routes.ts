import { Routes, Router } from '@angular/router';
import { Home } from './pages/home/home';
import { signedInGuard, visitorGuard,adminGuard } from './core/auth-guards';

export const routes: Routes = [
  { path: '', component: Home, title: 'CAR-HMS' },
   {
    path: 'hikes',
    loadComponent: () => import('./pages/browse-hikes/browse-hikes').then((m) => m.BrowseHikes),
    title: 'Browse Hikes — CAR-HMS',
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
{
  path: 'hikes/:hikeId/sign-up',
  canActivate: [signedInGuard],
  loadComponent: () => import('./pages/sign-up/sign-up').then((m) => m.SignUp),
},
{
  path: 'my-sign-ups',
  canActivate: [signedInGuard],
  loadComponent: () => import('./pages/my-sign-ups/my-sign-ups').then((m) => m.MySignUps),
},
{
  path: 'profile',
  canActivate: [signedInGuard],
  loadComponent: () => import('./pages/profile/profile').then((m) => m.Profile),
  title: 'My Profile — CAR-HMS',
},
{
  path: 'admin/hikers',
  canActivate: [adminGuard],
  loadComponent: () => import('./pages/admin-hikers/admin-hikers').then((m) => m.AdminHikers),
  title: 'Update Hiker — CAR-HMS',
},
  { path: '**', redirectTo: '' },
];


