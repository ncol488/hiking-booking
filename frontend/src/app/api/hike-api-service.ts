import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable,map,throwError } from 'rxjs';
import { BrowseHikeResult, HikeSearch } from '../models/hike';



@Injectable({ providedIn: 'root' })
export class HikeApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/hikes'; // relative: goes through proxy.conf.json

 
  browse(search: HikeSearch = {}): Observable<BrowseHikeResult[]> {
    let params = new HttpParams();
    if (search.trail?.trim()) params = params.set('trail', search.trail.trim());
    if (search.date) params = params.set('date', search.date);
    if (search.difficulty) params = params.set('difficulty', search.difficulty);
    return this.http.get<BrowseHikeResult[]>(this.baseUrl, { params });
  }


  getHike(hikeId: string): Observable<BrowseHikeResult> {
  return this.browse().pipe(
    map((hikes) => {
      const hike = hikes.find((h) => h.hikeId === hikeId);
      if (!hike) throw { status: 404 };
      return hike;
    }),
  );
}

}