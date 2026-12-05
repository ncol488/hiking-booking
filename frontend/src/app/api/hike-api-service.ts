import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { BrowseHikeResult, CreateHikeRequest, CreatedHike, HikeSearch  } from '../models/hike';
import { RegisterHikerRequest, RegisteredHiker } from '../models/hiker';

@Injectable({ providedIn: 'root' })
export class HikeApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/hikes'; // relative: goes through proxy.conf.json

  /** Browse Hikes: GET /api/hikes?trail=&date=&difficulty= (open hikes, sorted by date). */
  browse(search: HikeSearch = {}): Observable<BrowseHikeResult[]> {
    let params = new HttpParams();
    if (search.trail?.trim()) params = params.set('trail', search.trail.trim());
    if (search.date) params = params.set('date', search.date);
    if (search.difficulty) params = params.set('difficulty', search.difficulty);

    return this.http.get<BrowseHikeResult[]>(this.baseUrl, { params });
  }

  create(request: CreateHikeRequest): Observable<CreatedHike> {
    return this.http.post<CreatedHike>(this.baseUrl, request);
  }

  cancel(hikeId: string, reason: string): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/${hikeId}/cancel`, { reason });
  }

}
