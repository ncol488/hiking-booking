import { Routes, Router } from '@angular/router';
import { Home } from './pages/home/home';
import { Signin } from './pages/signin/signin';
import { CreateHike } from './pages/createhike/createhike';
import { CancelHike } from './pages/cancelhike/cancelhike';
import { TrailUsageReport} from './pages/trailusagereport/trailusagereport';
import { AuthenticationService } from './authentication-service';
import { inject } from '@angular/core';
import { AdminTools } from './pages/admintools/admintools';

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
  { path: 'signin', component: Signin, title: 'Sign In' },
  {path : 'createhike', component: CreateHike, title: 'Create Hike'},
  {path : 'cancelhike', component: CancelHike, title: 'Cancel Hike'},
  {path: 'trailusagereport', component: TrailUsageReport, title: 'Trail Usage Report'},
  { path: 'admin', component: AdminTools, title: 'Admin Tools' },
  { path: '**', redirectTo: '' },
];
