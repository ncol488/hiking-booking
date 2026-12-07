import { ComponentFixture, TestBed } from "@angular/core/testing";
import { Signin } from './signin';
import { FormsModule, ReactiveFormsModule } from "@angular/forms";
import { provideHttpClient, withInterceptorsFromDi } from "@angular/common/http";
import { HttpTestingController, provideHttpClientTesting } from "@angular/common/http/testing";
import { provideRouter } from '@angular/router';

describe('Signin', () => {
    let component: Signin;
    let fixture: ComponentFixture<Signin>;
    let httpTestingController: HttpTestingController;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [FormsModule, ReactiveFormsModule, Signin],
            providers: [provideHttpClient(withInterceptorsFromDi()), provideHttpClientTesting(),provideRouter([]),]
        }).compileComponents();
        httpTestingController = TestBed.inject(HttpTestingController);
    });

    beforeEach(() => {
        fixture = TestBed.createComponent(Signin);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
    it('should display the sign-in heading', () => {
        const heading = fixture.nativeElement.querySelector('h1');
        expect(heading.textContent).toContain('Sign In');
    });

    it('should show an error when email and password are empty', () => {
        component.email = '';
        component.password = '';

        component.signIn();

        expect(component.message()).toBe(
            'Please enter your email and password.'
        );
    });

    it('should call the authentication service with entered credentials', () => {
        component.email = 'hiker@carhms.example';
        component.password = 'Hiker#2026';

        component.signIn();

        const request = httpTestingController.expectOne('/api/auth/me');

        expect(request.request.method).toBe('GET');
        expect(request.request.headers.has('Authorization')).toBe(true);

        request.flush({
            email: 'hiker@carhms.example',
            roles: ['HIKER'],
            hikerId: 'test-hiker-id'
        });
    });

    it('should display an error when sign-in fails', () => {
        component.email = 'hiker@carhms.example';
        component.password = 'wrongpassword';

        component.signIn();

        const request = httpTestingController.expectOne('/api/auth/me');

        request.flush(
            { message: 'Unauthorized' },
            { status: 401, statusText: 'Unauthorized' }
        );
        expect(component.message()).toBe('Invalid email or password.');
    });
});