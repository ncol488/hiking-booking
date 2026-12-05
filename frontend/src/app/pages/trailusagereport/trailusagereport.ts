import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import {HttpClient, HttpParams} from '@angular/common/http';
import { TrailSummary } from '../../models/trail';
import { TrailApiService } from '../../api/trail-api-service';
import { AuthenticationService } from '../../authentication-service';


export interface TrailUsageReportDto {
  trailId: string;
  periodStart: string;
  periodEnd: string;
  totalHikes: number;
  totalParticipants: number;
  cancelledHikesCount: number;
}

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-trailusagereport',
  styleUrl: './trailusagereport.css',
  templateUrl: './trailusagereport.html',
})
export class TrailUsageReport implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/reports/trail-usage';
  private readonly trailApi = inject(TrailApiService);

  protected readonly allowed = inject(AuthenticationService).hasRole('ADMINISTRATOR');
  protected readonly trails = signal<TrailSummary[]>([]);
  protected  report = signal<TrailUsageReportDto | null>(null);
  protected readonly loading = signal(false);
  protected readonly loadingTrails = signal(false);
  protected  message = signal('');

  protected readonly reportForm = inject(FormBuilder).nonNullable.group({
    trailId: ['', Validators.required],
    startDate: ['', Validators.required],
    endDate: ['', Validators.required],
  });

 ngOnInit(): void {
   if(this.allowed){
     this.loadTrails();
     }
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

    createReport():void{
      this.message.set('');
      this.report.set(null);
      const { trailId, startDate, endDate } = this.reportForm.getRawValue();
      if (!trailId || !startDate || !endDate) {
        this.message.set('Please select a trail, start date, and end date.');
        return;
      }

      if (startDate > endDate) {
        this.message.set('The report start date must not be after its end date.');
        return;
      }

      this.loading.set(true);

      const params = new HttpParams()
      .set('trailId', trailId)
      .set('startDate', startDate)
      .set('endDate', endDate);

      this.http.get<TrailUsageReportDto>(this.apiUrl, { params }).subscribe({
        next: (data) => {
          this.report.set(data);
          this.loading.set(false);
          },
        error: (err) => {
          this.message.set(err.error?.message || 'Unable to generate the trail usage report.');
          this.loading.set(false);
          },
         });
        }

    resetReport(): void {
        this.reportForm.reset();
        this.report.set(null);
        this.message.set('');
      }
  }

