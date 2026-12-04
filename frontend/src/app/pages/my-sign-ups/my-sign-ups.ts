import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { SignUpApiService } from '../../api/sign-up-api-service';
import { MySignUp } from '../../models/sign-up';

/** Cancel Sign-Up: the signed-in hiker's active sign-ups, each with a Cancel button. */
@Component({
  selector: 'app-my-sign-ups',
  imports: [DatePipe, RouterLink],
  templateUrl: './my-sign-ups.html',
})
export class MySignUps implements OnInit {
  private readonly signUpApi = inject(SignUpApiService);

  protected readonly signUps = signal<MySignUp[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly success = signal<string | null>(null);
  protected readonly confirmingId = signal<string | null>(null);   // row asking "are you sure?"
  protected readonly cancellingId = signal<string | null>(null);   // row being cancelled

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.signUpApi.mySignUps().subscribe({
      next: (list) => {
        this.signUps.set(list);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Could not load your sign-ups.');
        this.loading.set(false);
      },
    });
  }

  cancel(s: MySignUp): void {
    this.cancellingId.set(s.signUpId);
    this.error.set(null);
    this.success.set(null);
    this.signUpApi.cancel(s.hikeId, s.signUpId).subscribe({
      next: () => {
        this.cancellingId.set(null);
        this.confirmingId.set(null);
        this.success.set(`Your sign-up for ${s.title} was cancelled.`);
        this.load(); // refresh: waitlist positions may have changed
      },
      error: (err: HttpErrorResponse) => {
        this.cancellingId.set(null);
        this.confirmingId.set(null);
        this.error.set(err.error?.message ?? 'Could not cancel the sign-up.');
      },
    });
  }
}
