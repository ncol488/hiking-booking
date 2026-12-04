import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { HttpErrorResponse } from '@angular/common/http';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { switchMap } from 'rxjs';
import { HikerApiService } from '../../api/hiker-api-service';
import { AuthenticationService } from '../../authentication-service';
import { SKILL_LABELS, SkillLevel } from '../../models/hike';
import { RegisterHikerRequest } from '../../models/hiker';

/** Age in full years on today's date. */
function ageOf(dob: string): number {
  const birth = new Date(`${dob}T00:00:00`);
  const today = new Date();
  let age = today.getFullYear() - birth.getFullYear();
  const beforeBirthday =
    today.getMonth() < birth.getMonth() ||
    (today.getMonth() === birth.getMonth() && today.getDate() < birth.getDate());
  if (beforeBirthday) age--;
  return age;
}

function isMinor(dob: string): boolean {
  return !!dob && ageOf(dob) < 18;
}

/** Form-level rules: passwords match; guardian name required for minors. */
function registrationRules(form: AbstractControl): ValidationErrors | null {
  const v = form.value;
  const errors: ValidationErrors = {};
  if (v.password && v.confirmPassword && v.password !== v.confirmPassword) errors['passwordMismatch'] = true;
  if (isMinor(v.dateOfBirth) && !v.guardianName?.trim()) errors['guardianRequired'] = true;
  return Object.keys(errors).length ? errors : null;
}

@Component({
  selector: 'app-register-hiker',
  imports: [ReactiveFormsModule],
  templateUrl: './register-hiker.html',
})
export class RegisterHiker {
  private readonly hikerApi = inject(HikerApiService);
  private readonly auth = inject(AuthenticationService);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder).nonNullable;

  protected readonly skillLevels = Object.entries(SKILL_LABELS) as [SkillLevel, string][];
  protected readonly today = new Date().toISOString().slice(0, 10);
  protected readonly submitting = signal(false);
  protected readonly serverError = signal<string | null>(null);

  protected readonly form = this.fb.group(
    {
      invitationCode: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(8)]], // backend requires 8+
      confirmPassword: ['', Validators.required],
      name: ['', Validators.required],
      phone: ['', Validators.required],
      dateOfBirth: ['', Validators.required],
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
      skillLevel: ['' as SkillLevel | '', Validators.required],
      guardianName: [''],
      waiverAccepted: [false, Validators.requiredTrue],
    },
    { validators: registrationRules },
  );

  // Show the guardian field only for hikers under 18.
  private readonly dob = toSignal(this.form.controls.dateOfBirth.valueChanges, { initialValue: '' });
  protected readonly minor = computed(() => isMinor(this.dob()));

  /** True when a field should show its error (touched and invalid). */
  protected invalid(path: string): boolean {
    const c = this.form.get(path);
    return !!c && c.invalid && c.touched;
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const request: RegisterHikerRequest = {
      invitationCode: v.invitationCode.trim(),
      email: v.email.trim(),
      password: v.password,
      name: v.name.trim(),
      phone: v.phone.trim(),
      dateOfBirth: v.dateOfBirth,
      address: { ...v.address, unitNumber: v.address.unitNumber.trim() || null },
      emergencyContact: v.emergencyContact,
      skillLevel: v.skillLevel as SkillLevel,
      waiverAccepted: v.waiverAccepted,
      guardianName: this.minor() ? v.guardianName.trim() : null,
    };

    this.submitting.set(true);
    this.serverError.set(null);

    // Register, then sign in with the same credentials, then go browse hikes.
    this.hikerApi
      .register(request)
      .pipe(switchMap(() => this.auth.signIn(request.email, request.password)))
      .subscribe({
        next: () => this.router.navigateByUrl('/hikes'),
        error: (err: HttpErrorResponse) => {
          this.serverError.set(err.error?.message ?? 'Registration failed. Please try again.');
          this.submitting.set(false);
        },
      });
  }
}