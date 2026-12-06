import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthenticationService } from '../../authentication-service';

@Component({
  selector: 'app-home',
  imports: [RouterLink],
  template: `
    <div class="container py-5">
     
      <div class="row justify-content-center text-center py-4 py-md-5">
        <div class="col-lg-8">
          <span class="badge rounded-pill text-bg-success-subtle text-success border border-success-subtle px-3 py-2 mb-3 fw-semibold">
            Ottawa &amp; Gatineau Trail Network
          </span>

          <h1 class="display-5 fw-bold text-dark mb-3">
            Capital Region Hiking Management System
          </h1>

          <p class="lead text-body-secondary mb-4 mx-auto" style="max-width: 600px;">
            Explore upcoming guided hikes across the Capital Region, find trails matched to your skill level, and manage your sign-ups in one place.
          </p>

          <div class="d-flex flex-wrap justify-content-center gap-3">
            <a routerLink="/hikes" class="btn btn-success btn-lg rounded-pill px-4 fw-semibold">
              Browse Hikes
            </a>

            @if (auth.isSignedIn()) {
              <a routerLink="/my-sign-ups" class="btn btn-outline-success btn-lg rounded-pill px-4 fw-semibold">
                My Sign-ups
              </a>
            } @else {
              <a routerLink="/register" class="btn btn-outline-success btn-lg rounded-pill px-4 fw-semibold">
                Create Account
              </a>
            }
          </div>
        </div>
      </div>

     
      <div class="row g-4 mt-3">
        <div class="col-md-4">
          <div class="card h-100 border-0 shadow-sm text-center p-4">
            <div class="card-body">
              <div class="d-inline-flex align-items-center justify-content-center bg-success-subtle text-success rounded-circle mb-3" style="width: 48px; height: 48px;">
                <span class="fw-bold fs-5">1</span>
              </div>
              <h2 class="h5 fw-bold">Skill-Matched Trails</h2>
              <p class="text-body-secondary small mb-0">
                Filter hikes by trail, date, or difficulty,from Beginner walks to Expert climbs tailored to your profile.
              </p>
            </div>
          </div>
        </div>

        <div class="col-md-4">
          <div class="card h-100 border-0 shadow-sm text-center p-4">
            <div class="card-body">
              <div class="d-inline-flex align-items-center justify-content-center bg-success-subtle text-success rounded-circle mb-3" style="width: 48px; height: 48px;">
                <span class="fw-bold fs-5">2</span>
              </div>
              <h2 class="h5 fw-bold">Instant Sign-Up &amp; Waitlists</h2>
              <p class="text-body-secondary small mb-0">
                Reserve open spots immediately or join the waitlist automatically when popular hikes fill up.
              </p>
            </div>
          </div>
        </div>

        <div class="col-md-4">
          <div class="card h-100 border-0 shadow-sm text-center p-4">
            <div class="card-body">
              <div class="d-inline-flex align-items-center justify-content-center bg-success-subtle text-success rounded-circle mb-3" style="width: 48px; height: 48px;">
                <span class="fw-bold fs-5">3</span>
              </div>
              <h2 class="h5 fw-bold">Manage Your Schedule</h2>
              <p class="text-body-secondary small mb-0">
                Track confirmed hikes, monitor your waitlist position, and update your hiker profile anytime.
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
})
export class Home {
  protected readonly auth = inject(AuthenticationService);
}