import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HikeApiService } from '../../api/hike-api-service';
import { SignUpApiService } from '../../api/sign-up-api-service';
import { BrowseHikeResult, SKILL_LABELS } from '../../models/hike';
import { SignUpResult } from '../../models/sign-up';

/** Sign Up for Hike: confirm step, then the result (confirmed or waitlisted at position N). */
@Component({
  selector: 'app-sign-up',
  imports: [DatePipe, RouterLink],
  templateUrl: './sign-up.html',
})
export class SignUp implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly hikeApi = inject(HikeApiService);
  private readonly signUpApi = inject(SignUpApiService);

  protected readonly labels = SKILL_LABELS;
  protected readonly hike = signal<BrowseHikeResult | null>(null);
  protected readonly result = signal<SignUpResult | null>(null);
  protected readonly loading = signal(true);
  protected readonly submitting = signal(false);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    const hikeId = this.route.snapshot.paramMap.get('hikeId')!;
    this.hikeApi.getHike(hikeId).subscribe({
      next: (hike) => {
        this.hike.set(hike);
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.error.set(err.status === 404 ? 'This hike is not open for sign-up.' : 'Could not load the hike.');
        this.loading.set(false);
      },
    });
  }

  confirm(): void {
    const hike = this.hike();
    if (!hike) return;
    this.submitting.set(true);
    this.error.set(null);
    this.signUpApi.signUp(hike.hikeId).subscribe({
      next: (result) => {
        this.result.set(result);
        this.submitting.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.error.set(err.error?.message ?? 'Sign-up failed. Please try again.');
        this.submitting.set(false);
      },
    });
  }
}
