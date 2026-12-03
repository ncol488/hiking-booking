import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { AuthenticationService } from './authentication-service';

describe('AuthenticationService', () => {
    let service: AuthenticationService;

    beforeEach(() => {
        sessionStorage.clear();
        TestBed.configureTestingModule({
            providers: [provideHttpClient(), provideRouter([])],
        });

        service = TestBed.inject(AuthenticationService);
    });

    afterEach(() => {
        sessionStorage.clear();
    });

    it('should be created', () => {
        expect(service).toBeTruthy();
    });

    it('should initially be signed out', () => {
        expect(service.isSignedIn()).toBe(false);
        expect(service.getUser()).toBeNull();
    });

    it('should sign out successfully', () => {
        service.signOut();
        expect(service.isSignedIn()).toBe(false);
        expect(service.getUser()).toBeNull();
    });

    it('should return false for a role when no user is signed in', () => {
        expect(service.hasRole('HIKER')).toBe(false);
    });

    it('should return empty authorization headers when signed out', () => {
        expect(
            service.getAuthorizationHeaders().has('Authorization')
        ).toBe(false);
    });
});
