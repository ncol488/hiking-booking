import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthenticationService } from "../../authentication-service";
import { RouterLink } from '@angular/router';

@Component({
    selector: 'app-signin',
    standalone: true,
    imports: [FormsModule, RouterLink],
    templateUrl: './signin.html',
    styleUrl: './signin.css',
})

export class Signin {
    private authenticationService = inject(AuthenticationService);
     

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
       
      },
      error: (err: HttpErrorResponse) => {
        this.loading = false;
        this.message = err.status === 401 ? 'Invalid email or password.' : 'Could not sign in. Please try again.';
      },
    });
  }
}
