import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';

/** Mirrors CurrentUserResponse from AuthController (GET /api/auth/me). */
export interface CurrentUser {
  email: string;
  roles: string[];          // "HIKER", "HIKING_ORGANIZER", "ADMINISTRATOR"
  hikerId: string | null;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  // HTTP Basic: credentials go on every request. Kept in memory only (lost on refresh),
  // never in localStorage, because they are the raw password.
  private readonly credentials = signal<string | null>(null);

  readonly user = signal<CurrentUser | null>(null);
  readonly isSignedIn = computed(() => this.user() !== null);

  hasRole(role: string): boolean {
    return this.user()?.roles.includes(role) ?? false;
  }

  authorizationHeader(): string | null {
    const c = this.credentials();
    return c ? `Basic ${c}` : null;
  }

  /** Verifies the credentials by calling /api/auth/me; stores them only if that succeeds. */
  signIn(email: string, password: string): Observable<CurrentUser> {
    this.credentials.set(btoa(`${email}:${password}`));
    return this.http.get<CurrentUser>('/api/auth/me').pipe(
      tap({
        next: (u) => this.user.set(u),
        error: () => this.signOut(),
      }),
    );
  }

  signOut(): void {
    this.credentials.set(null);
    this.user.set(null);
  }
}