package seg3x02.hikingsystem.application.dtos.queries

import seg3x02.hikingsystem.domain.notification.entities.SignUpStatus
import java.time.LocalDateTime
import java.util.UUID

/** Sign Up for Hike: what the hiker sees afterwards (confirmed, or waitlisted at position N). */
data class SignUpResultDto(
    val signUpId: UUID,
    val hikeId: UUID,
    val status: SignUpStatus,
    val waitlistPosition: Int?,   // null unless WAITLISTED
)

/** Cancel Sign-Up, step 1: one active sign-up of the hiker on a hike that still accepts cancellations. */
data class MySignUpDto(
    val signUpId: UUID,
    val hikeId: UUID,
    val title: String,
    val trailName: String,
    val startDateTime: LocalDateTime,
    val registrationDeadline: LocalDateTime,
    val status: SignUpStatus,
    val waitlistPosition: Int?,
)
