import { Component, inject, signal } from '@angular/core';
import { Observable } from 'rxjs';
import { AdminApiService, TriggerResponse } from '../../api/admin-api-service';
import { AuthenticationService } from '../../authentication-service';

@Component({
  imports: [],
  selector: 'app-admintools',
  styleUrl: './admintools.css',
  templateUrl: './admintools.html',
})
export class AdminTools {
  private readonly adminApi = inject(AdminApiService);
  protected readonly allowed = inject(AuthenticationService).hasRole('ADMINISTRATOR');

  protected readonly running = signal<'close' | 'reminders' | null>(null);
  protected readonly message = signal('');
  protected readonly success = signal('');

  closeHikes(): void{
    this.run('close', this.adminApi.closeHikes());
  }

  sendReminders():void{
    this.run('reminders', this.adminApi.sendReminders());
  }

  private run(action: 'close' | 'reminders', request: Observable<TriggerResponse>): void{
    this.message.set('');
    this.success.set('');
    this.running.set(action);

    request.subscribe({
      next: (res) => {
        this.success.set(res.message);
        this.running.set(null);
      },
      error:(err) => {
        this.message.set(err.error?.message || 'The action could not be completed. Try again.');
        this.running.set(null);
        },
      });

  }
  }
