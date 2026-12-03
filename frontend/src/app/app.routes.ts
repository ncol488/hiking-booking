import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { Signin } from './pages/signin/signin';

export const routes: Routes = [
  { path: '', component: Home, title: 'CAR-HMS' },
  { path: 'signin', component: Signin, title: 'Sign In' },
  { path: '**', redirectTo: '' },
];
