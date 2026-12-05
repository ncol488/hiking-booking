import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface TriggerResponse{
  message:string;
  }
@Injectable({providedIn: 'root'})
export class AdminApiService{
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/admin/triggers';

  closeHikes(): Observable<TriggerResponse>{
    return this.http.post<TriggerResponse>(`${this.baseUrl}/close-hikes`, null);
    }

  sendReminders(): Observable<TriggerResponse>{
    return this.http.post<TriggerResponse>(`${this.baseUrl}/hike-reminders`, null);
    }
 }
