import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthenticationService } from "../../authentication-service";
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

@Component({
    selector: 'app-signin',
    standalone: true,
    imports: [FormsModule, RouterLink],
    templateUrl: './signin.html',
    styleUrl: './signin.css',
})

export class Signin {
    private authenticationService = inject(AuthenticationService);
     private readonly router = inject(Router);
     private readonly route = inject(ActivatedRoute);

    email = '';
    password = '';
    message = '';
    loading = false;

    signIn(): void {
        this.message = '';
        if (!this.email.trim() || !this.password) {
            this.message = 'Please enter your email and password.';
            return;
        }

        this.loading = true;

        this.authenticationService.signIn(this.email, this.password).subscribe({
        next: () => {
        this.loading = false;
        this.password = '';
       
        const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
        this.router.navigateByUrl(returnUrl?.startsWith('/') ? returnUrl : '/hikes');
      },
      error: (err: HttpErrorResponse) => {
        this.loading = false;
        this.message = err.status === 401 ? 'Invalid email or password.' : 'Could not sign in. Please try again.';
      },
    });
  }
}
