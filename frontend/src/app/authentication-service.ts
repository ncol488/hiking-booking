import { Injectable, inject, signal } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

export interface CurrentUser {
    email: string;
    roles: string[];
    hikerId: string | null;
}

@Injectable({
    providedIn: 'root',
})

export class AuthenticationService {

    private readonly credentialsKey = 'carhms_credentials';
    private readonly userKey = 'carhms_user'

    private http = inject(HttpClient);
    private router = inject(Router);

    private currentUser = signal<CurrentUser | null>(this.readStoredUser());

    signIn(email: string, password: string): Observable<CurrentUser> {
        const credentials = this.encode(`${email.trim()}:${password}`);
        const headers = new HttpHeaders({ Authorization: `Basic ${credentials}` });

        return this.http.get<CurrentUser>('/api/auth/me', { headers }).pipe(
            tap((user) => {
                sessionStorage.setItem(this.credentialsKey, credentials);
                sessionStorage.setItem(this.userKey, JSON.stringify(user));
                this.currentUser.set(user);
                this.router.navigate(['/']);
            }),
        );
    }

    signOut(): void {
        sessionStorage.removeItem(this.credentialsKey);
        sessionStorage.removeItem(this.userKey);
        this.currentUser.set(null);
        this.router.navigate(['/']);
    }

    getUser(): CurrentUser | null {
        return this.currentUser();
    }

    isSignedIn(): boolean {
        return this.currentUser() !== null;
    }

    hasRole(role: string): boolean {
        return this.currentUser()?.roles.includes(role) ?? false;
    }

    getAuthorizationHeaders(): HttpHeaders {
        const credentials = sessionStorage.getItem(this.credentialsKey);
        return credentials 
            ? new HttpHeaders({ Authorization: `Basic ${credentials}` }): new HttpHeaders();
    }

    private encode(value: string): string {
        const bytes = new TextEncoder().encode(value);
        const binary = Array.from(bytes, (byte) => String.fromCharCode(byte)).join('');
        return btoa(binary);
    }

    private readStoredUser(): CurrentUser | null {
        const credentials = sessionStorage.getItem(this.credentialsKey);
        const stored = sessionStorage.getItem(this.userKey);
        if (!credentials || !stored) {
            return null;
        }
        try {
            return JSON.parse(stored) as CurrentUser;
        } catch {
            sessionStorage.removeItem(this.credentialsKey);
            sessionStorage.removeItem(this.userKey);
            return null;
        }
    }
}