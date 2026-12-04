import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { HikeApiService } from '../../api/hike-api-service';
import { AuthenticationService } from '../../authentication-service';
import { BrowseHikeResult, SKILL_LABELS, SkillLevel } from '../../models/hike';

@Component({
  selector: 'app-browse-hikes',
  imports: [ReactiveFormsModule, RouterLink, DatePipe],
  templateUrl: './browse-hikes.html',
})
export class BrowseHikes implements OnInit {
  private readonly hikeApi = inject(HikeApiService);
  protected readonly auth = inject(AuthenticationService);

  protected readonly difficulties = Object.entries(SKILL_LABELS) as [SkillLevel, string][];
  protected readonly labels = SKILL_LABELS;

  protected readonly hikes = signal<BrowseHikeResult[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly searchForm = inject(FormBuilder).nonNullable.group({
    trail: '',
    date: '',
    difficulty: '' as SkillLevel | '',
  });

  ngOnInit(): void {
    this.search(); // no filters = all open hikes sorted by date
  }

  search(): void {
    this.loading.set(true);
    this.error.set(null);
    this.hikeApi.browse(this.searchForm.getRawValue()).subscribe({
      next: (hikes) => {
        this.hikes.set(hikes);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Could not load hikes. Please try again.');
        this.loading.set(false);
      },
    });
  }

  clear(): void {
    this.searchForm.reset();
    this.search();
  }

  /** LocalDateTime has no zone, so the browser parses it as local time (what we want). */
  protected startOf(hike: BrowseHikeResult): Date {
    return new Date(hike.startDateTime);
  }

  /** java.time.Duration arrives as ISO-8601, e.g. "PT3H30M". */
  protected durationLabel(iso: string): string {
    const m = /^PT(?:(\d+)H)?(?:(\d+)M)?/.exec(iso);
    if (!m) return iso;
    const h = Number(m[1] ?? 0);
    const min = Number(m[2] ?? 0);
    return [h ? `${h} h` : '', min ? `${min} min` : ''].filter(Boolean).join(' ') || '0 min';
  }

  protected badgeClass(level: SkillLevel): string {
    return { BEGINNER: 'text-bg-success', INTERMEDIATE: 'text-bg-warning', EXPERT: 'text-bg-danger' }[level];
  }
}