import { Component, inject, OnInit, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HikeApiService } from '../../api/hike-api-service';
import { BrowseHikeResult } from '../../models/hike';
import { AuthenticationService } from '../../authentication-service';

@Component({
  imports: [ReactiveFormsModule, DatePipe],
  selector: 'app-cancelhike',
  styleUrl: './cancelhike.css',
  templateUrl: './cancelhike.html',
})
export class CancelHike implements OnInit {
  private readonly hikeApi = inject(HikeApiService);
  private readonly auth = inject(AuthenticationService);

  protected readonly allowed = this.auth.hasRole('HIKING_ORGANIZER') || this.auth.hasRole('ADMINISTRATOR');
  protected readonly hikes = signal<BrowseHikeResult[]>([]);
  protected readonly loading = signal(false);
  protected readonly loadingHikes = signal(false);
  protected readonly message = signal('');
  protected readonly success = signal('');

  protected readonly cancelForm = inject(FormBuilder).nonNullable.group({
    hikeId: ['', Validators.required],
    reason: ['', [Validators.required, Validators.maxLength(500)]],
  });

  ngOnInit():void{
    if(this.allowed){
    this.loadHikes();
    }
  }

  private loadHikes(): void {
    this.loadingHikes.set(true);
    this.hikeApi.browse().subscribe({
      next: (data) => {
        this.hikes.set(data);
        this.loadingHikes.set(false);
      },
      error: () => {
        this.message.set('Failed to load hikes.');
        this.loadingHikes.set(false);
      },
    });
  }

  cancelHike(): void {
      this.message.set('');
      this.success.set('');
      const { hikeId, reason } = this.cancelForm.getRawValue();

      if (!reason.trim()) {
        this.message.set('Please enter a reason for the cancellation.');
        return;
      }

      const hike = this.hikes().find((h) => h.hikeId === hikeId);
      if (!confirm(`Cancel "${hike?.title}"? All sign-ups will be cancelled and hikers will be emailed.`)) {
        return;
      }

      this.loading.set(true);
      this.hikeApi.cancel(hikeId, reason.trim()).subscribe({
        next: () => {
          this.loading.set(false);
          this.success.set(`"${hike?.title}" was cancelled and the affected hikers were notified.`);
          this.cancelForm.reset();
          this.loadHikes(); // the cancelled hike disappears from the list
        },
        error: (err) => {
          this.message.set(err.error?.message || 'Unable to cancel the hike.');
          this.loading.set(false);
        },
      });
    }

  }
