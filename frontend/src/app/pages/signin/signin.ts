import { Component, inject, signal } from '@angular/core';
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
    // Signals, so the page redraws when a sign-in fails (the app runs without zone.js).
    readonly message = signal('');
    readonly loading = signal(false);

    signIn(): void {
        this.message.set('');
        if (!this.email.trim() || !this.password) {
            this.message.set('Please enter your email and password.');
            return;
        }

        this.loading.set(true);

        this.authenticationService.signIn(this.email, this.password).subscribe({
        next: () => {
        this.loading.set(false);
        this.password = '';
       
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        this.message.set(err.status === 401 ? 'Invalid email or password.' : 'Could not sign in. Please try again.');
      },
    });
  }
}
