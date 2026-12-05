import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { TrailSummary } from '../models/trail';

@Injectable({ providedIn: 'root' })
export class TrailApiService {
  private readonly http = inject(HttpClient);

  list(): Observable<TrailSummary[]> {
    return this.http.get<TrailSummary[]>('/api/trails');
  }
}
