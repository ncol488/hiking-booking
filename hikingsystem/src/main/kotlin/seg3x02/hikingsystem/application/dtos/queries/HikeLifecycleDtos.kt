package seg3x02.hikingsystem.application.dtos.queries

import java.time.Duration
import java.time.LocalDateTime
import java.util.UUID

data class CreateHikeDto(
    val organizerEmail: String,
    val title: String,
    val description: String,
    val trailName: String,
    val startDateTime: LocalDateTime,
    val duration: Duration,
    val registrationDeadline: LocalDateTime,
    val capacity: Int,
)

data class CloseHikeDto(
    val hikeId: UUID,
)

data class CancelHikeDto(
    val hikeId: UUID,
    val cancelledByEmail: String,
    val cancellationReason: String,
)

data class SendHikeReminderDto(
    val hikeId: UUID,
)
