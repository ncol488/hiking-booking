export type SignUpStatus = 'CONFIRMED' | 'WAITLISTED' | 'CANCELLED';

/** POST /api/hikes/{hikeId}/sign-ups */
export interface SignUpResult {
  signUpId: string;
  hikeId: string;
  status: SignUpStatus;
  waitlistPosition: number | null;
}

/** GET /api/hikers/me/sign-ups */
export interface MySignUp {
  signUpId: string;
  hikeId: string;
  title: string;
  trailName: string;
  startDateTime: string;          // LocalDateTime
  registrationDeadline: string;   // LocalDateTime
  status: SignUpStatus;
  waitlistPosition: number | null;
}
