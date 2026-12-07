import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthenticationService } from '../../authentication-service';

@Component({
  selector: 'app-home',
  imports: [RouterLink],
  styles: `
    .home-hero { max-width: 44rem; }
    .home-kicker {
      font-weight: 700;
      font-size: 0.8rem;
      letter-spacing: 0.12em;
      text-transform: uppercase;
      color: var(--moss);
      margin-bottom: 0.75rem;
    }
    .home-feature {
      border-top: 3px solid var(--forest);
      padding-top: 1rem;
      height: 100%;
    }
  `,
  template: `
    <div class="container py-5">
      <section class="home-hero py-4 py-md-5">
        <p class="home-kicker">Ottawa &amp; Gatineau trail network</p>

        <h1 class="display-5 mb-3">Capital Region Hiking<br />Management System</h1>

        <p class="lead text-body-secondary mb-4">
          Explore upcoming guided hikes across the Capital Region, find trails matched to your skill level,
          and manage your sign-ups in one place.
        </p>

        <div class="d-flex flex-wrap gap-3">
          <a routerLink="/hikes" class="btn btn-success btn-lg px-4">Browse Hikes</a>

          @if (auth.isSignedIn()) {
            <a routerLink="/my-sign-ups" class="btn btn-outline-success btn-lg px-4">My Sign-ups</a>
          } @else {
            <a routerLink="/register" class="btn btn-outline-success btn-lg px-4">Create Account</a>
          }
        </div>
      </section>

      <section class="row g-4 mt-2">
        <div class="col-md-4">
          <div class="home-feature">
            <h2 class="h5">Skill-matched trails</h2>
            <p class="text-body-secondary mb-0">
              Filter hikes by trail, date, or difficulty, from beginner walks to expert climbs suited to your profile.
            </p>
          </div>
        </div>

        <div class="col-md-4">
          <div class="home-feature">
            <h2 class="h5">Instant sign-up and waitlists</h2>
            <p class="text-body-secondary mb-0">
              Reserve an open spot right away, or join the waitlist automatically when a popular hike fills up.
            </p>
          </div>
        </div>

        <div class="col-md-4">
          <div class="home-feature">
            <h2 class="h5">Manage your schedule</h2>
            <p class="text-body-secondary mb-0">
              Track confirmed hikes, check your waitlist position, and update your hiker profile at any time.
            </p>
          </div>
        </div>
      </section>
    </div>
  `,
})
export class Home {
  protected readonly auth = inject(AuthenticationService);
}