import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { RegisterHikerRequest, RegisteredHiker } from '../models/hiker';

@Injectable({ providedIn: 'root' })
export class HikerApiService {
  private readonly http = inject(HttpClient);

  /** Register Hiker: public (permitAll). */
  register(request: RegisterHikerRequest): Observable<RegisteredHiker> {
    return this.http.post<RegisteredHiker>('/api/hikers/register', request);
  }
}