import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {HttpClient, HttpParams} from '@angular/common/http';

export interface TrailUsageReportDto {
  trailId: string;
  periodStart: string;
  periodEnd: string;
  totalHikes: number;
  totalParticipants: number;
  cancelledHikesCount: number;
}

@Component({
  imports: [FormsModule],
  selector: 'app-trailusagereport',
  styleUrl: './trailusagereport.css',
  templateUrl: './trailusagereport.html',
})
export class TrailUsageReport {
  private http = inject(HttpClient);
  private apiUrl = '/api/reports/trail-usage';

  trailId = "";
  message = "";
  startDate = "";
  endDate ="";
  loading = false;
  reportExists = false
  report: TrailUsageReportDto | null = null;

    trails = [
        { id: 'PASTE-PINK-LAKE-UUID', name: 'Pink Lake Trail', difficulty: 'Beginner' },
        { id: 'PASTE-LAURIAULT-UUID', name: 'Lauriault Trail', difficulty: 'Intermediate' },
        { id: 'PASTE-KING-MOUNTAIN-UUID', name: 'King Mountain Trail', difficulty: 'Intermediate' },
        { id: 'PASTE-WOLF-TRAIL-UUID', name: 'Wolf Trail', difficulty: 'Expert' },
        { id: 'PASTE-LUSKVILLE-FALLS-UUID', name: 'Luskville Falls Trail', difficulty: 'Expert' },
        { id: 'PASTE-SKI-TRAIL-1-UUID', name: 'Ski Trail 1 (skiing only)', difficulty: 'Beginner' },
    ];

    createReport():void{
      console.log("hi");
      this.message = '';
      if (this.startDate > this.endDate) {
        this.message = 'The report start date must not be after its end date.';
        return;
      }

      this.loading = true;

      const params = new HttpParams()
      .set('trailId', this.trailId)
      .set('startDate', this.startDate)
      .set('endDate', this.endDate);

      this.http.get<TrailUsageReportDto>(this.apiUrl, { params }).subscribe({
        next: (data) => {
          this.report = data;
          this.loading = false;
          this.reportExists = true;
          },

        error: (err) => {
          this.message = err.error?.message || 'Unable to generate the trail usage report.';
          this.loading = false;
          },
          });
        }

    resetReport(): void {
        this.report = null;
        this.message = '';
      }
  }
