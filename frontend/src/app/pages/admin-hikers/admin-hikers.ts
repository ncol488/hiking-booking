import { Component, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { switchMap } from 'rxjs';
import { AdminHikerApiService } from '../../api/admin-hiker-api-service';
import { SKILL_LABELS } from '../../models/hike';
import { HikerProfile, MembershipStatus } from '../../models/hiker-profile';

// Update Hiker (administrator): find a hiker by email, then change membership, certification, organizer level. 
@Component({
  selector: 'app-admin-hikers',
  imports: [ReactiveFormsModule],
  templateUrl: './admin-hikers.html',
})
export class AdminHikers {
  private readonly api = inject(AdminHikerApiService);
  private readonly fb = inject(FormBuilder).nonNullable;

  protected readonly skillLabels = SKILL_LABELS;
  protected readonly statuses: MembershipStatus[] = ['ACTIVE', 'INACTIVE'];

  protected readonly hikerId = signal<string | null>(null);
  protected readonly hiker = signal<HikerProfile | null>(null);
  protected readonly searching = signal(false);
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly saved = signal(false);

  protected readonly searchForm = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
  });

  protected readonly form = this.fb.group({
    membershipStatus: ['ACTIVE' as MembershipStatus],
    organizerLevel: ['PARTICIPANT'],
    certificationNumber: [''],
    certificationIssueDate: [''],
    certificationExpiryDate: [''],
  });

  search(): void {
    if (this.searchForm.invalid) {
      this.searchForm.markAllAsTouched();
      return;
    }
    this.searching.set(true);
    this.error.set(null);
    this.saved.set(false);
    this.hiker.set(null);

    this.api
      .findByEmail(this.searchForm.getRawValue().email.trim())
      .pipe(switchMap(({ hikerId }) => {
        this.hikerId.set(hikerId);
        return this.api.getHiker(hikerId);
      }))
      .subscribe({
        next: (h) => {
          this.show(h);
          this.searching.set(false);
        },
        error: (err: HttpErrorResponse) => {
          this.error.set(err.error?.message ?? 'No hiker found with that email.');
          this.searching.set(false);
        },
      });
  }

  save(): void {
    const id = this.hikerId();
    if (!id) return;
    const v = this.form.getRawValue();
    if (v.organizerLevel === 'ORGANIZER' &&
    !(v.certificationNumber.trim() && v.certificationIssueDate && v.certificationExpiryDate)) {
  this.error.set('To make this hiker an organizer, add the certificate number, issue date and expiry date.');
  return;
}
    const certEntered = v.certificationNumber.trim() || v.certificationIssueDate || v.certificationExpiryDate;

    this.saving.set(true);
    this.error.set(null);
    this.saved.set(false);
    this.api
      .updateHiker(id, {
        email: this.hiker()!.email, 
        membershipStatus: v.membershipStatus,
        organizerLevel: v.organizerLevel,
        // Certification only if something was entered; the backend wants all three fields together.
        certificationNumber: certEntered ? v.certificationNumber.trim() : null,
        certificationIssueDate: certEntered ? v.certificationIssueDate || null : null,
        certificationExpiryDate: certEntered ? v.certificationExpiryDate || null : null,
      })
      .subscribe({
        next: (h) => {
          this.show(h);
          this.saving.set(false);
          this.saved.set(true);
        },
        error: (err: HttpErrorResponse) => {
          this.error.set(err.error?.message ?? 'Could not save the changes.');
          this.saving.set(false);
        },
      });
  }

  private show(h: HikerProfile): void {
    this.hiker.set(h);
    this.form.reset({
      membershipStatus: h.membershipStatus ?? 'ACTIVE',
      organizerLevel: h.organizerLevel ?? 'PARTICIPANT',
      certificationNumber: h.certificationNumber ?? '',
      certificationIssueDate: h.certificationIssueDate ?? '',
      certificationExpiryDate: h.certificationExpiryDate ?? '',
    });
  }
}
