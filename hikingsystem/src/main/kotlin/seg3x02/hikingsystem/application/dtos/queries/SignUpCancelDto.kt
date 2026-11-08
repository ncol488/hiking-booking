package seg3x02.hikingsystem.application.dtos.queries

import seg3x02.hikingsystem.domain.notification.entities.HikerId
import java.util.UUID

data class SignUpCancelDto(
    val signUpId: UUID,
    val hikerId: UUID,
    val hikeId: UUID
)
