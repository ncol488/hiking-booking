import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { HikerProfile } from '../models/hiker-profile';

// Update Hiker (administrator). Backend: /api/admin/** is ADMINISTRATOR only. */
@Injectable({ providedIn: 'root' })
export class AdminHikerApiService {
  private readonly http = inject(HttpClient);

  
  findByEmail(email: string): Observable<{ hikerId: string }> {
    return this.http.post<{ hikerId: string }>('/api/admin/hikers/lookup', { email });
  }

  getHiker(hikerId: string): Observable<HikerProfile> {
    return this.http.get<HikerProfile>(`/api/admin/hikers/${hikerId}`);
  }

  updateHiker(hikerId: string, changes: Partial<HikerProfile>): Observable<HikerProfile> {
    return this.http.put<HikerProfile>(`/api/admin/hikers/${hikerId}`, changes);
  }
}
