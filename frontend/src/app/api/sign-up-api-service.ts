import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { MySignUp, SignUpResult } from '../models/sign-up';

/** The hiker is always the signed-in user: no hiker id is ever sent. */
@Injectable({ providedIn: 'root' })
export class SignUpApiService {
  private readonly http = inject(HttpClient);

  signUp(hikeId: string): Observable<SignUpResult> {
    return this.http.post<SignUpResult>(`/api/hikes/${hikeId}/sign-ups`, null);
  }

  mySignUps(): Observable<MySignUp[]> {
    return this.http.get<MySignUp[]>('/api/hikers/me/sign-ups');
  }

  cancel(hikeId: string, signUpId: string): Observable<void> {
    return this.http.post<void>(`/api/hikes/${hikeId}/sign-ups/${signUpId}/cancellation`, null);
  }
}
