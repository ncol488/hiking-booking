import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { TrailSummary } from '../../models/trail';
import { TrailApiService } from '../../api/trail-api-service';
import { HikeApiService } from '../../api/hike-api-service';
import { AuthenticationService } from '../../authentication-service';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-createhike',
  styleUrl: './createhike.css',
  templateUrl: './createhike.html',
})
export class CreateHike implements OnInit {
  private readonly trailApi = inject(TrailApiService);
  private readonly hikeApi = inject(HikeApiService);
  private readonly router = inject(Router);
  protected readonly allowed = inject(AuthenticationService).hasRole('HIKING_ORGANIZER');

  protected readonly trails = signal<TrailSummary[]>([]);
  protected readonly loading = signal(false);
  protected readonly loadingTrails = signal(false);
  protected readonly message = signal('');

  protected readonly hikeForm = inject(FormBuilder).nonNullable.group({
    title: ['', Validators.required],
    description: ['', Validators.required],
    trailId: ['', Validators.required],
    startDateTime: ['', Validators.required],
    durationHours: [1, [Validators.required, Validators.min(0.5)]],
    registrationDeadline: ['', Validators.required],
    capacity: [1, [Validators.required, Validators.min(1)]],
  });

  ngOnInit(): void {
    if(this.allowed) {this.loadTrails();}
  }

  private loadTrails(): void {
    this.loadingTrails.set(true);
    this.trailApi.list().subscribe({
      next: (data) => {
        this.trails.set(data);
        this.loadingTrails.set(false);
      },
      error: () => {
        this.message.set('Failed to load trails.');
        this.loadingTrails.set(false);
      },
    });
  }

  createHike(): void{
    this.message.set('');
    const form = this.hikeForm.getRawValue();

    if (form.registrationDeadline >= form.startDateTime) {
      this.message.set('The registration deadline must be before the hike starts.');
      return;
    }

    this.loading.set(true);
    this.hikeApi.create(form).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate(['/hikes']);
        },
      error: (err) => {
        this.message.set(err.error?.message || 'Unable to create the hike.');
        this.loading.set(false);
        },
        });
      }
    }
