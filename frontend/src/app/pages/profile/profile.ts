import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { SKILL_LABELS, SkillLevel } from '../../models/hike';
import { HikerProfile } from '../../models/hiker-profile';


@Component({
  selector: 'app-profile',
  imports: [ReactiveFormsModule],
  templateUrl: './profile.html',
})
export class Profile implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder).nonNullable;

  protected readonly skillLevels = Object.entries(SKILL_LABELS) as [SkillLevel, string][];
  protected readonly profile = signal<HikerProfile | null>(null);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly saved = signal(false);

  protected readonly form = this.fb.group({
    name: ['', Validators.required],
    phone: ['', Validators.required],
    skillLevel: ['' as SkillLevel | '', Validators.required],
    address: this.fb.group({
      street: ['', Validators.required],
      unitNumber: [''],
      city: ['', Validators.required],
      postalCode: ['', Validators.required],
    }),
    emergencyContact: this.fb.group({
      name: ['', Validators.required],
      phone: ['', Validators.required],
    }),
  });

  ngOnInit(): void {
    this.http.get<HikerProfile>('/api/hikers/me').subscribe({
      next: (p) => {
        this.show(p);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Could not load your profile.');
        this.loading.set(false);
      },
    });
  }

  protected invalid(path: string): boolean {
    const c = this.form.get(path);
    return !!c && c.invalid && c.touched;
  }

  save(): void {
    const current = this.profile();
    if (!current) return;
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    // Only the hiker's own fields are sent; the backend ignores anything else on /me anyway.
    const body = {
      email: current.email,
      name: v.name.trim(),
      phone: v.phone.trim(),
      skillLevel: v.skillLevel,
      address: { ...v.address, unitNumber: v.address.unitNumber.trim() || null },
      emergencyContact: v.emergencyContact,
    };

    this.saving.set(true);
    this.error.set(null);
    this.saved.set(false);
    this.http.put<HikerProfile>('/api/hikers/me', body).subscribe({
      next: (p) => {
        this.show(p);
        this.saving.set(false);
        this.saved.set(true);
      },
      error: (err: HttpErrorResponse) => {
        this.error.set(err.error?.message ?? 'Could not save your profile.');
        this.saving.set(false);
      },
    });
  }

  
  private show(p: HikerProfile): void {
    this.profile.set(p);
    this.form.reset({
      name: p.name ?? '',
      phone: p.phone ?? '',
      skillLevel: p.skillLevel ?? '',
      address: {
        street: p.address?.street ?? '',
        unitNumber: p.address?.unitNumber ?? '',
        city: p.address?.city ?? '',
        postalCode: p.address?.postalCode ?? '',
      },
      emergencyContact: {
        name: p.emergencyContact?.name ?? '',
        phone: p.emergencyContact?.phone ?? '',
      },
    });
  }
}
