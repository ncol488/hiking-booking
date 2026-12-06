// Mirrors BrowseHikesDto / BrowseHikeResultDto on the backend (application/dtos/queries).

export type SkillLevel = 'BEGINNER' | 'INTERMEDIATE' | 'EXPERT';

export const SKILL_LABELS: Record<SkillLevel, string> = {
  BEGINNER: 'Beginner',
  INTERMEDIATE: 'Intermediate',
  EXPERT: 'Expert',
};

/** BrowseHikeResultDto as JSON. */
export interface BrowseHikeResult {
  hikeId: string;
  title: string;
  description: string;
  trailName: string;
  startDateTime: string;         // LocalDateTime: "2027-06-06T09:00:00" (no zone = local time)
  duration: string;              // java.time.Duration: ISO-8601, e.g. "PT3H30M"
  registrationDeadline: string;  // LocalDateTime
  difficulty: SkillLevel;
  organizerName: string;
  remainingSpots: number;
  matchesSkillLevel: boolean | null; // highlight: at the hiker's level or one above (null for visitors)
  canSignUp: boolean | null;         // hiker may sign up: active member, at most one level above (null for visitors)
}

/** Query params for GET /api/hikes. The viewer's identity comes from the auth header, not here. */
export interface HikeSearch {
  trail?: string;
  date?: string;                 // "yyyy-MM-dd" from <input type="date">
  difficulty?: SkillLevel | '';
}

export interface CreateHikeRequest {
  title: string;
  description: string;
  trailId: string;
  startDateTime: string;         // "2026-12-20T09:00" from <input type="datetime-local">
  durationHours: number;
  registrationDeadline: string;  // same format as startDateTime
  capacity: number;
}

export interface CreatedHike {
  hikeId: string;
}
