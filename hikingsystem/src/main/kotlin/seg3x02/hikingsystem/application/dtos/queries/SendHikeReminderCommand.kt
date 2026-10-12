package seg3x02.hikingsystem.application.dtos.queries

import java.util.UUID

data class SendHikeReminderCommand(
    val hikeId: UUID,
)
