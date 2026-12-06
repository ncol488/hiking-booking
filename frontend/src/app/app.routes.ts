import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { signedInGuard, visitorGuard, adminGuard } from './core/auth-guards';

export const routes: Routes = [
  { path: '', component: Home, title: 'CAR-HMS' },
  {
    path: 'hikes',
    loadComponent: () => import('./pages/browse-hikes/browse-hikes').then((m) => m.BrowseHikes),
    title: 'Browse Hikes — CAR-HMS',
  },
  {
    path: 'signin',
    canActivate: [visitorGuard],
    loadComponent: () => import('./pages/signin/signin').then((m) => m.Signin),
    title: 'Sign In — CAR-HMS',
  },
  {
    path: 'register',
    canActivate: [visitorGuard],
    loadComponent: () => import('./pages/register-hiker/register-hiker').then((m) => m.RegisterHiker),
    title: 'Create Account — CAR-HMS',
  },

  // Hiker
  {
    path: 'hikes/:hikeId/sign-up',
    canActivate: [signedInGuard],
    loadComponent: () => import('./pages/sign-up/sign-up').then((m) => m.SignUp),
    title: 'Sign Up for Hike — CAR-HMS',
  },
  {
    path: 'my-sign-ups',
    canActivate: [signedInGuard],
    loadComponent: () => import('./pages/my-sign-ups/my-sign-ups').then((m) => m.MySignUps),
    title: 'My Sign-ups — CAR-HMS',
  },
  {
    path: 'profile',
    canActivate: [signedInGuard],
    loadComponent: () => import('./pages/profile/profile').then((m) => m.Profile),
    title: 'My Profile — CAR-HMS',
  },

  // Organizer and administrator (each page also checks the role and explains when it is missing)
  {
    path: 'createhike',
    loadComponent: () => import('./pages/createhike/createhike').then((m) => m.CreateHike),
    title: 'Create Hike — CAR-HMS',
  },
  {
    path: 'cancelhike',
    loadComponent: () => import('./pages/cancelhike/cancelhike').then((m) => m.CancelHike),
    title: 'Cancel Hike — CAR-HMS',
  },
  {
    path: 'trailusagereport',
    loadComponent: () => import('./pages/trailusagereport/trailusagereport').then((m) => m.TrailUsageReport),
    title: 'Trail Usage Report — CAR-HMS',
  },
  {
    path: 'admin',
    loadComponent: () => import('./pages/admintools/admintools').then((m) => m.AdminTools),
    title: 'Admin Tools — CAR-HMS',
  },
  {
    path: 'admin/hikers',
    canActivate: [adminGuard],
    loadComponent: () => import('./pages/admin-hikers/admin-hikers').then((m) => m.AdminHikers),
    title: 'Update Hiker — CAR-HMS',
  },

  { path: '**', redirectTo: '' },
];
