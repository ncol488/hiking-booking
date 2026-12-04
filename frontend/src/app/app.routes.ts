import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { Signin } from './pages/signin/signin';
import { CreateHike } from './pages/createhike/createhike';
import { CancelHike } from './pages/cancelhike/cancelhike';

export const routes: Routes = [
  { path: '', component: Home, title: 'CAR-HMS' },
  { path: 'signin', component: Signin, title: 'Sign In' },
  {path : 'createhike', component: CreateHike, title: 'Create Hike'},
  {path : 'cancelhike', component: CancelHike, title: 'Cancel Hike'},
  { path: '**', redirectTo: '' },
];
