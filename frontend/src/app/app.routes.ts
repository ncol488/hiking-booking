import { Routes, Router } from '@angular/router';
import { Home } from './pages/home/home';

export const routes: Routes = [
  { path: '', component: Home, title: 'CAR-HMS' },
  { path: '**', redirectTo: '' },
];


